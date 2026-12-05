package online.bingzi.bilibili.video.internal.http

/** 只保留状态码，不将登录凭证、响应正文或请求参数写入日志。 */
internal class BilibiliHttpException(val statusCode: Int) : IllegalStateException("B站 HTTP $statusCode") {
    val isRiskControl: Boolean get() = statusCode == 412 || statusCode == 429
}
