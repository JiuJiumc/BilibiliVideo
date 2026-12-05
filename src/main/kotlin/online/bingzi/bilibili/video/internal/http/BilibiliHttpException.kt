package online.bingzi.bilibili.video.internal.http

/** 仅记录固定接口路径和状态码，不记录请求参数、登录凭证或响应正文。 */
internal class BilibiliHttpException(val statusCode: Int, val endpoint: String = "") :
    IllegalStateException("B站 HTTP $statusCode${if (endpoint.isEmpty()) "" else " [$endpoint]"}") {
    val isRiskControl: Boolean get() = statusCode == 412 || statusCode == 429
}
