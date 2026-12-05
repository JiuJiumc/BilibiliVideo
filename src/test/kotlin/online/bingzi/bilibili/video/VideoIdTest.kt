package online.bingzi.bilibili.video

import online.bingzi.bilibili.video.internal.bilibili.VideoId
import org.junit.jupiter.api.Test
import kotlin.test.*

class VideoIdTest {
    @Test fun `old and large current video ids decode without HTTP`() {
        assertEquals(2L, VideoId.aid("BV1xx411c7mD"))
        assertEquals(170001L, VideoId.aid("BV17x411w7KC"))
        assertEquals(455017605L, VideoId.aid("BV1Q541167Qg"))
        // 当前活动：已由B站视频详情真实返回的aid，超过旧版32位范围。
        assertEquals(117661199566201L, VideoId.aid("BV1oHyjzMEXM"))
    }

    @Test fun `invalid ids fail rather than querying another video`() {
        for (invalid in listOf("", "bv17x411w7KC", "BV17x411w7K", "BV17x411w7K0", "BV1FFFFFFFFF")) {
            assertFailsWith<IllegalArgumentException>(invalid) { VideoId.aid(invalid) }
        }
    }
}
