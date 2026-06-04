package com.iden.ussdsandbox.data.parser

import com.google.gson.Gson
import com.iden.ussdsandbox.domain.model.CustomParserConfig
import com.iden.ussdsandbox.domain.model.ProtocolStrategy

/** Resolves a [ProtocolStrategy] (plus optional custom config) to a concrete parser. */
class UssdParserFactory(private val gson: Gson) {

    fun create(strategy: ProtocolStrategy, customConfig: CustomParserConfig): UssdResponseParser =
        when (strategy) {
            ProtocolStrategy.AFRICAS_TALKING -> AfricasTalkingParser()
            ProtocolStrategy.MTN_DIRECT -> MtnDirectParser(gson)
            ProtocolStrategy.AIRTEL_DIRECT -> AirtelDirectParser(gson)
            ProtocolStrategy.CUSTOM -> CustomParser(customConfig, gson)
        }
}
