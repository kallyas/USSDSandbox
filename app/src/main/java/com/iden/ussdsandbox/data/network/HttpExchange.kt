package com.iden.ussdsandbox.data.network

/**
 * A fully captured HTTP round-trip. Produced by [UssdNetworkClient] which never
 * throws — transport failures surface as a non-null [error] with a null
 * [statusCode], so the resilience layer above can branch without try/catch.
 */
data class HttpExchange(
    val method: String,
    val url: String,
    val requestHeaders: String,
    val requestBody: String,
    val statusCode: Int?,
    val responseBody: String,
    val latencyMillis: Long,
    val error: Throwable?,
) {
    val isTransportFailure: Boolean get() = error != null
    val isHttpSuccess: Boolean get() = error == null && statusCode in 200..299
}
