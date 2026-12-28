package online.bingzi.bilibili.video.internal.ui

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

/** 会话不存活体玩家；每个会话最多有一个待调度刷新，旧回调不能覆盖新显示。 */
internal class QrDisplaySessions<T>(private val capacity: () -> Int) {
    class Entry<T>(slot: Int, val deadline: Long, val payload: T, val video: Boolean = false) {
        var slot = slot
            private set

        // 只在玩家实体线程移动覆盖层，切槽不续期。
        fun follow(held: Int, restore: (Int) -> Unit): Boolean {
            if (held == slot) return true
            if (!video) return false
            restore(slot)
            slot = held
            return true
        }
        val queued = AtomicBoolean(false)
    }
    private val entries = ConcurrentHashMap<UUID, Entry<T>>()
    @Synchronized fun put(id: UUID, entry: Entry<T>): Boolean {
        if (!entries.containsKey(id) && entries.size >= capacity()) return false
        entries[id] = entry
        return true
    }
    fun get(id: UUID) = entries[id]
    fun current(id: UUID, entry: Entry<T>) = entries[id] === entry
    fun remove(id: UUID): Entry<T>? = entries.remove(id)
    fun remove(id: UUID, entry: Entry<T>) = entries.remove(id, entry)
    fun contains(id: UUID) = entries.containsKey(id)
    fun forEach(action: (UUID, Entry<T>) -> Unit) = entries.forEach(action)
    fun clear() = entries.clear()
}
