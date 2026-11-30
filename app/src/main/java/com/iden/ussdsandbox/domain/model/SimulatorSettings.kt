package com.iden.ussdsandbox.domain.model

/** The live simulator configuration: protocol, endpoint and subscriber identity. */
data class SimulatorSettings(
    val strategy: ProtocolStrategy = ProtocolStrategy.AFRICAS_TALKING,
    val targetUrl: String = "http://10.0.2.2:8000/ussd",
    val phoneNumber: String = "256770000000",
    val serviceCode: String = "*123#",
    val operator: OperatorCode = OperatorCode.DEFAULTS.first(),
    val customConfig: CustomParserConfig = CustomParserConfig(),
)

/**
 * User-supplied key/regex mappings powering [ProtocolStrategy.CUSTOM]. Lets a
 * developer point the parser at bespoke JSON keys or raw-text regex matches
 * without code changes.
 */
data class CustomParserConfig(
    val asJson: Boolean = true,
    val messageKey: String = "text",
    val statusKey: String = "status",
    /** Comma-separated values of [statusKey] that mean the session is closed. */
    val closeValues: String = "END,CLOSE,RELEASE",
    /** Raw-text mode: regex whose match marks a *closed* session. */
    val closeRegex: String = "(?i)^END",
    /** Raw-text mode: regex prefix to strip from the displayed text. */
    val stripRegex: String = "(?i)^(CON|END)\\s+",
    val jsonAsRequest: Boolean = true,
)
