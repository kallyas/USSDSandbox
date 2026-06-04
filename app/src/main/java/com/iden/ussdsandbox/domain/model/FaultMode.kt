package com.iden.ussdsandbox.domain.model

/**
 * Network interceptor fault injection modes. When set to anything other than
 * [NONE] the repository synthesises the fault locally instead of (or on top of)
 * hitting the real endpoint, so the app's resilience layer can be exercised.
 */
enum class FaultMode(val label: String, val httpCode: Int?) {
    NONE("No fault", null),
    HTTP_500("HTTP 500 · Server Error", 500),
    HTTP_503("HTTP 503 · Service Unavailable", 503),
    HTTP_404("HTTP 404 · Not Found", 404),
    SOCKET_DROP("Hard socket dropout", null),
}
