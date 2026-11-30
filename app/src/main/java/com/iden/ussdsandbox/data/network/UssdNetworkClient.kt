package com.iden.ussdsandbox.data.network

import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineDispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Buffer
import java.io.IOException

/**
 * The single choke-point for all outbound traffic. Executes the request on an IO
 * dispatcher inside a guarded block so that no `500`, malformed payload, timeout or
 * socket drop can ever escape as an unhandled exception.
 */
class UssdNetworkClient(
    private val client: OkHttpClient,
    private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun execute(request: Request): HttpExchange {
        val started = System.currentTimeMillis()
        val headers = request.renderHeaders()
        val body = request.bodyAsString()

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
