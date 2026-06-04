package com.iden.ussdsandbox.data.network

import com.iden.ussdsandbox.domain.model.FaultMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineDispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Buffer
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * The single choke-point for all outbound traffic. Applies synthetic latency and
 * fault injection, then executes the request on an IO dispatcher inside a guarded
 * block so that no `500`, malformed payload, timeout or socket drop can ever
 * escape as an unhandled exception.
 */
class UssdNetworkClient(
    private val client: OkHttpClient,
    private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun execute(
        request: Request,
        latencyMs: Long,
        faultMode: FaultMode,
    ): HttpExchange {
        val started = System.currentTimeMillis()
        val headers = request.renderHeaders()
        val body = request.bodyAsString()

        // Synthetic latency runs before the request is fired.
        if (latencyMs > 0) delay(latencyMs)

        // Local fault injection short-circuits the real network entirely.
        faultMode.synthesise(request, headers, body, started)?.let { return it }

        return runCatching {
            withContext(ioDispatcher) {
                client.newCall(request).execute().use { response ->
                    val responseBody = response.body?.string().orEmpty()
                    HttpExchange(
                        method = request.method,
                        url = request.url.toString(),
                        requestHeaders = headers,
                        requestBody = body,
                        statusCode = response.code,
                        responseBody = responseBody,
                        latencyMillis = elapsed(started),
                        error = null,
                    )
                }
            }
        }.getOrElse { throwable ->
            // Connectivity errors (timeouts, DNS, refused, reset) land here.
            HttpExchange(
                method = request.method,
                url = request.url.toString(),
                requestHeaders = headers,
                requestBody = body,
                statusCode = null,
                responseBody = "",
                latencyMillis = elapsed(started),
                error = throwable as? Exception ?: IOException(throwable),
            )
        }
    }

    private fun FaultMode.synthesise(
        request: Request,
        headers: String,
        body: String,
        started: Long,
    ): HttpExchange? = when (this) {
        FaultMode.NONE -> null
        FaultMode.SOCKET_DROP -> HttpExchange(
            method = request.method,
            url = request.url.toString(),
            requestHeaders = headers,
            requestBody = body,
            statusCode = null,
            responseBody = "",
            latencyMillis = elapsed(started),
            error = SocketTimeoutException("Simulated hard socket dropout"),
        )
        else -> HttpExchange(
            method = request.method,
            url = request.url.toString(),
            requestHeaders = headers,
            requestBody = body,
            statusCode = httpCode,
            responseBody = """{"error":"Simulated $httpCode response from fault injector"}""",
            latencyMillis = elapsed(started),
            error = null,
        )
    }

    private fun elapsed(started: Long): Long = System.currentTimeMillis() - started

    private fun Request.renderHeaders(): String = buildString {
        append("$method $url\n")
        headers.forEach { (name, value) -> append("$name: $value\n") }
        body?.contentType()?.let { append("Content-Type: $it\n") }
    }.trimEnd()

    private fun Request.bodyAsString(): String = runCatching {
        val copy = newBuilder().build().body ?: return ""
        Buffer().use { buffer ->
            copy.writeTo(buffer)
            buffer.readUtf8()
        }
    }.getOrDefault("<unreadable body>")
}
