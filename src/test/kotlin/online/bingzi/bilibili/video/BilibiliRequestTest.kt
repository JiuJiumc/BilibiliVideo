package online.bingzi.bilibili.video

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import online.bingzi.bilibili.video.internal.http.BilibiliHttpClient
import online.bingzi.bilibili.video.internal.http.BilibiliHttpException
import org.junit.jupiter.api.Test
import kotlin.test.*

class BilibiliRequestTest {
    @Test fun `public metadata omits cookie and authenticated request preserves it`() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("{\"code\":0}"))
            BilibiliHttpClient.get<Map<String, Int>>(server.url("/view?bvid=BVtest").toString())
            assertNull(server.takeRequest().getHeader("Cookie"))
            server.enqueue(MockResponse().setBody("{\"code\":0}"))
            BilibiliHttpClient.get<Map<String, Int>>(server.url("/favoured").toString(), "SESSDATA=test; bili_jct=test")
            assertEquals("SESSDATA=test; bili_jct=test", server.takeRequest().getHeader("Cookie"))
        }
    }
    @Test fun `risk response is typed and never reported as a negative triple status`() {
        MockWebServer().use { server ->
            for (status in listOf(412, 429, 500)) {
                server.enqueue(MockResponse().setResponseCode(status).setBody("private response"))
                val error = assertFailsWith<BilibiliHttpException> {
                    BilibiliHttpClient.get<Map<String, Int>>(server.url("/view?secret=do-not-log").toString())
                }
                assertEquals(status, error.statusCode)
                assertEquals(status in listOf(412,429), error.isRiskControl)
                assertFalse(error.message!!.contains("private response"))
                assertFalse(error.message!!.contains("do-not-log"))
                assertEquals("/view", error.endpoint)
            }
        }
    }
}
