package com.iden.ussdsandbox.domain.model

/** A telecommunication operator (MCC+MNC) used to spoof the `networkCode` field. */
data class OperatorCode(
    val code: String,
    val label: String,
) {
    val display: String get() = "$code · $label"

    companion object {
        /** A small, representative catalogue of East/West African operators. */
        val DEFAULTS: List<OperatorCode> = listOf(
            OperatorCode("64110", "MTN Uganda"),
            OperatorCode("64114", "Airtel Uganda"),
            OperatorCode("64111", "Uganda Telecom"),
            OperatorCode("63902", "Safaricom Kenya"),
            OperatorCode("63903", "Airtel Kenya"),
            OperatorCode("62130", "MTN Nigeria"),
            OperatorCode("62120", "Airtel Nigeria"),
            OperatorCode("65510", "Vodacom South Africa"),
            OperatorCode("64002", "Vodacom Tanzania"),
            OperatorCode("64004", "Airtel Tanzania"),
        )
    }
}
