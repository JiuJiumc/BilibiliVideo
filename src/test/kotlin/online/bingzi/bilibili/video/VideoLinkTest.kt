package online.bingzi.bilibili.video

import online.bingzi.bilibili.video.internal.command.VideoLink
import net.kyori.adventure.text.event.ClickEvent
import org.junit.jupiter.api.Test
import kotlin.test.*

class VideoLinkTest {
    @Test fun opensSelectedVideo() {
        for (id in listOf("BV1oHyjzMEXM", "BV1abcdefghJ")) {
            val action = VideoLink.action(id)
            assertEquals(ClickEvent.Action.OPEN_URL, action.action())
            assertEquals("https://www.bilibili.com/video/$id", (action.payload() as ClickEvent.Payload.Text).value())
        }
    }
    @Test fun rejectsUrlsAndExtraParameters() {
        for (id in listOf("", "https://example.org", "BV1oHyjzMEXM?x=1"))
            assertFailsWith<IllegalArgumentException> { VideoLink.action(id) }
    }
}
