package online.bingzi.bilibili.video.internal.command

import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.format.NamedTextColor
import online.bingzi.bilibili.video.internal.Messages
import org.bukkit.entity.Player

internal object VideoLink {
    fun action(bvid: String): ClickEvent<ClickEvent.Payload.Text> {
        require(Regex("BV1[A-Za-z0-9]{9}").matches(bvid))
        return ClickEvent.openUrl("https://www.bilibili.com/video/$bvid")
    }

    fun show(player: Player, bvid: String) {
        val link = action(bvid)
        fun label(key: String) = Component.text(Messages.text("command.video-$key", "bvid" to bvid))
        val open = label("open").color(NamedTextColor.GOLD)
        val dialog = Dialog.create { factory ->
            factory.empty()
                .base(DialogBase.builder(label("title").color(NamedTextColor.GOLD))
                    .body(listOf(DialogBody.plainMessage(label("tip")))).build())
                .type(DialogType.confirmation(
                    ActionButton.create(open, Component.text((link.payload() as ClickEvent.Payload.Text).value()), 150, DialogAction.staticAction(link)),
                    ActionButton.create(label("close"), null, 100, null)))
        }
        player.showDialog(dialog)
    }
}
