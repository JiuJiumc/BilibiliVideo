package online.bingzi.bilibili.video.internal.nms

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.Optional

/** 26.2 Mojang映射发包；只反射公开运行时接口，不使用版本门禁或字节码转换。 */
class NMSPacketHandlerImpl : NMSPacketHandler() {
    private val craftPackage = Bukkit.getServer().javaClass.packageName
    private val itemClass = Class.forName("net.minecraft.world.item.ItemStack")
    private val packetClass = Class.forName("net.minecraft.network.protocol.Packet")
    private val craftItem = Class.forName("$craftPackage.inventory.CraftItemStack")
        .getMethod("asNMSCopy", ItemStack::class.java)
    private val craftPlayer = Class.forName("$craftPackage.entity.CraftPlayer").getMethod("getHandle")
    private val connectionField = craftPlayer.returnType.getField("connection")
    private val send = connectionField.type.getMethod("send", packetClass)
    private val networkConnection = connectionField.type.getField("connection")
    private val channelField = networkConnection.type.getField("channel")
    private val actionPacket = Class.forName("net.minecraft.network.protocol.game.ServerboundPlayerActionPacket")
    private val getAction = actionPacket.getMethod("getAction")
    private val slotConstructor = Class.forName("net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket")
        .getConstructor(Int::class.javaPrimitiveType, itemClass)
    private val mapId = Class.forName("net.minecraft.world.level.saveddata.maps.MapId")
    private val mapIdConstructor = mapId.getConstructor(Int::class.javaPrimitiveType)
    private val patchClass = Class.forName("net.minecraft.world.level.saveddata.maps.MapItemSavedData\$MapPatch")
    private val patchConstructor = patchClass.getConstructor(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, ByteArray::class.java)
    private val mapConstructor = Class.forName("net.minecraft.network.protocol.game.ClientboundMapItemDataPacket")
        .getConstructor(mapId, Byte::class.javaPrimitiveType, Boolean::class.javaPrimitiveType,
            Optional::class.java, Optional::class.java)

    private val directSlot = slotConstructor.declaringClass.getMethod("slot")
    private val single = Class.forName("net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket")
    private val full = Class.forName("net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket")
    private val intType = Integer.TYPE
    private val singleCtor = single.getConstructor(intType, intType, intType, itemClass)
    private val fullCtor = full.getConstructor(intType, intType, List::class.java, itemClass)
    private val singleId = single.getMethod("getContainerId")
    private val singleState = single.getMethod("getStateId")
    private val singleSlot = single.getMethod("getSlot")
    private val fullId = full.getMethod("containerId")
    private val fullState = full.getMethod("stateId")
    private val fullItems = full.getMethod("items")
    private val fullCursor = full.getMethod("carriedItem")

    // 仅操作此连接的发包快照，保留容器序号、光标物品及其他格；不读取玩家或改动共享包。
    private fun overlay(packet: Any, slot: Int, snapshot: Any): Any {
        val index = 36 + slot
        return when {
            slotConstructor.declaringClass.isInstance(packet) && directSlot.invoke(packet) == slot ->
                slotConstructor.newInstance(slot, snapshot)
            single.isInstance(packet) && singleId.invoke(packet) == 0 && singleSlot.invoke(packet) == index ->
                singleCtor.newInstance(0, singleState.invoke(packet), index, snapshot)
            full.isInstance(packet) && fullId.invoke(packet) == 0 -> {
                val items = fullItems.invoke(packet) as List<*>
                if (index !in items.indices) return packet
                val copy = items.toMutableList()
                copy[index] = snapshot
                fullCtor.newInstance(0, fullState.invoke(packet), copy, fullCursor.invoke(packet))
            }
            else -> packet
        }
    }

    private fun sendPacket(player: Player, packet: Any) {
        send.invoke(connectionField.get(craftPlayer.invoke(player)), packet)
    }
    override fun sendSlotItem(player: Player, slot: Int, item: ItemStack) {
        require(slot in 36..44) { "二维码只能覆盖快捷栏槽位" }
        // 26.2专用玩家背包包使用原始0..8槽位，不依赖容器窗口ID和stateId。
        sendPacket(player, slotConstructor.newInstance(slot - 36, craftItem.invoke(null, item)))
    }
    override fun refreshInventory(player: Player) { player.updateInventory() }
    override fun watchDrop(player: Player, slot: Int, item: ItemStack, onDrop: () -> Boolean): AutoCloseable {
        val listener = connectionField.get(craftPlayer.invoke(player))
        val channel = channelField.get(networkConnection.get(listener)) as io.netty.channel.Channel
        val snapshot = craftItem.invoke(null, item)
        return QrDropGuard(channel, { packet ->
            actionPacket.isInstance(packet) && (getAction.invoke(packet) as Enum<*>).name in setOf("DROP_ITEM", "DROP_ALL_ITEMS")
        }, { overlay(it, slot, snapshot) }, onDrop).also { it.install() }
    }
    override fun sendMapData(player: Player, mapId: Int, colors: ByteArray) {
        require(colors.size == 128 * 128)
        sendPacket(player, mapConstructor.newInstance(mapIdConstructor.newInstance(mapId), 0.toByte(), false,
            Optional.empty<Any>(), Optional.of(patchConstructor.newInstance(0, 0, 128, 128, colors))))
    }
}
