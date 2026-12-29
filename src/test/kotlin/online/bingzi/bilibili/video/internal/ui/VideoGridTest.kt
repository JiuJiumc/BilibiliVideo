package online.bingzi.bilibili.video.internal.ui

import online.bingzi.bilibili.video.internal.config.RewardConfigManager
import org.bukkit.configuration.file.YamlConfiguration
import kotlin.test.*
import java.io.File

class VideoGridTest {
    @Test fun linksAndOrder() {
        val y = YamlConfiguration()
        y.loadFromString("""
            reward:
              videos:
                BV1ZZZZZZZZZ: {}
                BV1000000000: {}
              video-links:
                - 'https://www.bilibili.com/video/BV1oHyjzMEXM/?p=3'
                - 'BV1A22222222'
        """.trimIndent())
        assertEquals(listOf("BV1A22222222", "BV1oHyjzMEXM", "BV1000000000", "BV1ZZZZZZZZZ"), RewardConfigManager.videoIds(y).reversed())
        for (bad in listOf("BV1ZZZZZZZZZ", "https://example.com/video/BV1oHyjzMEXM", "BV123", "b23.tv/example")) {
            y.set("reward.video-links", listOf(bad))
            assertFailsWith<IllegalArgumentException> { RewardConfigManager.videoIds(y) }
        }
    }

    @Test fun slotsAreDisjoint() {
        val actions = listOf("bind","previous","next","close") + List(9) { "card$it" }
        val all = actions.flatMap { VideoGrid.slots(it) }
        assertEquals((6..44).filter { it !in 38..40 }, all.sorted())
        for (i in 0..8) assertEquals((9+i*3..11+i*3).toList(), VideoGrid.slots("card$i"))
        assertFails { VideoGrid.slots("home") }
    }

    @Test fun allPages() {
        for (n in listOf(0,1,8,9,10,12,18,19,90,100,999)) {
            val ids = (1..n).toList().reversed()
            val result = (0 until VideoGrid.pages(n)).flatMap { p ->
                (0..8).mapNotNull { ids.getOrNull(VideoGrid.index(p,it)) }
            }
            assertEquals(ids, result)
            assertEquals(maxOf(1,(n+8)/9),VideoGrid.pages(n))
        }
    }

    @Test fun renderCases() {
        val folder=File("build/grid-cases").apply { mkdirs() }
        for (n in listOf(0,1,8,9,10,12,13,18,19,90,100,999,1000)) {
            val pages=VideoGrid.pages(n)
            for (p in setOf(0, minOf(1, pages-1),pages-1)) for (state in 0..2) {
                val run=VideoGrid.layout(n,p,state)
                assertEquals(0,run.length % 3)
                File(folder,"$n-$p-$state.txt").writeText(run)
                assertEquals(run, (VideoGrid.title(n,p,state) as net.kyori.adventure.text.TextComponent).content())
            }
        }
    }
}
