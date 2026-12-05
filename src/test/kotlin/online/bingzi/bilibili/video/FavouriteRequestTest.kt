package online.bingzi.bilibili.video

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import online.bingzi.bilibili.video.internal.bilibili.TripleActionApi
import online.bingzi.bilibili.video.internal.http.BilibiliHttpException
import org.junit.jupiter.api.Test
import kotlin.test.*

class FavouriteRequestTest {
    @Test fun `favourite uses one authenticated request with decoded aid and real result`() {
        MockWebServer().use { server ->
            for (favoured in listOf(true, false)) {
                server.enqueue(MockResponse().setBody("""{"code":0,"data":{"favoured":$favoured}}"""))
                assertEquals(favoured, TripleActionApi.favouredByBvid(
                    "test-session", "test-csrf", null, null, "BV1oHyjzMEXM",
                    server.url("/").toString().trimEnd('/')
                ))
                val request = server.takeRequest()
                assertEquals("/x/v2/fav/video/favoured?aid=117661199566201", request.path)
                assertEquals("SESSDATA=test-session; bili_jct=test-csrf", request.getHeader("Cookie"))
            }
            assertEquals(2, server.requestCount)
        }
    }

    @Test fun `favourite risk response fails and cannot become successful validation`() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(412))
            val failure = assertFailsWith<BilibiliHttpException> {
                TripleActionApi.favouredByBvid("test", "test", null, null, "BV1oHyjzMEXM",
                    server.url("/").toString().trimEnd('/'))
            }
            assertTrue(failure.isRiskControl)
            assertEquals("/x/v2/fav/video/favoured", failure.endpoint)
            assertEquals(1, server.requestCount)
        }
    }
}
