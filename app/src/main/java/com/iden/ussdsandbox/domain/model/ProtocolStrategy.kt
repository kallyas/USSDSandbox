package com.iden.ussdsandbox.domain.model

/**
 * The supported USSD gateway dialects. Each value maps to a concrete
 * [com.iden.ussdsandbox.data.parser.UssdResponseParser] via the parser factory.
 */
enum class ProtocolStrategy(val displayName: String, val description: String) {
    AFRICAS_TALKING(
        displayName = "Africa's Talking",
        description = "Form URL-encoded · cumulative *-separated text",
    ),
    MTN_DIRECT(
        displayName = "MTN Direct (SDP)",
        description = "JSON · single keystroke · action field",
    ),
    AIRTEL_DIRECT(
        displayName = "Airtel Direct",
        description = "JSON · single keystroke · sessionAction field",
    ),
    CUSTOM(
        displayName = "Custom Mapper",
        description = "User-defined JSON keys / regex",
    ),
}
