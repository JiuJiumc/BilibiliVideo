package online.bingzi.bilibili.video.internal.ui

import com.google.gson.JsonParser
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.ShadowColor
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration

/** 期号是列表序号，领奖和查看始终使用会话中保存的 BV 号。 */
internal object VideoGrid {
    const val SIZE = 9
    fun pages(total: Int) = 1 + (total - 1).coerceAtLeast(0) / SIZE
    fun index(page: Int, cell: Int) = page * SIZE + cell
    fun issue(n: Int) = "第" + n.toString().padStart(2, '0') + "期"
    fun slots(key: String): List<Int> = when (key) {
        "bind" -> listOf(6, 7, 8)
        "previous" -> listOf(36, 37)
        "next" -> listOf(41, 42)
        "close" -> listOf(43, 44)
        else -> {
            val i = key.removePrefix("card").toInt()
            require(i in 0 until SIZE)
            List(3) { 9 + 3 * i + it }
        }
    }

    private val font = Key.key("jj_blbl_grid_261229:list")
    private val glyph = checkNotNull(javaClass.getResourceAsStream("/grid-metrics.json"))
        .bufferedReader().use { reader ->
            JsonParser.parseReader(reader).asJsonObject.entrySet().associate { (name, value) ->
                name to (value.asJsonArray[0].asInt.toChar() to value.asJsonArray[1].asInt)
            }
        }

    // 与五行橘丘邮局共用逻辑原点。每次绘制后抵消实际字距，防止跨行累积。
    fun layout(total: Int, page: Int, account: Int): String = buildString {
        val count = pages(total)
        require(page in 0 until count && account in 0..2)
        fun shift(dx: Int) { require(dx in -256..256); append((0xe500 + dx).toChar()) }
        fun place(key: String, x: Int) {
            val (code, advance) = glyph.getValue(key)
            val offset = (x - 4) / 2 - 12
            shift(offset); append(code); shift(-offset - advance)
        }
        fun label(t: String, style: String, center: Int) {
            val step = if (style == "s") 4 else 6
            var start = center + 1 - t.sumOf { if (it.isDigit() || it == '/') step else 12 } / 2
            for (c in t) {
                place(style + (start % 2) + c, start)
                start += if (c.isDigit() || c == '/') step else 12
            }
        }
        repeat(4) { place("f$it", 4 + it % 2 * 184) }
        place(account.toString() + "b", 60)
        if (total == 0) place("empty", 140)
        repeat(SIZE) { i ->
            val idx = index(page, i)
            if (idx >= total) return@repeat
            val x = 28 + i % 3 * 108
            val row = (i / 3).toString()
            place(row + if (idx == 0) "hot" else "old", x)
            val n = total - idx
            label(if (n < 1000) issue(n) else n.toString(), row, x + if (idx == 0) 24 else 30)
        }
        val number = "${page + 1}/$count"
        label(number, if (number.length > 16) "s" else "p", 152)
    }
    fun title(total: Int, page: Int, account: Int): Component = Component.text(layout(total, page, account))
        .font(font).color(TextColor.color(0xffffff)).shadowColor(ShadowColor.none())
        .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, false)
}
