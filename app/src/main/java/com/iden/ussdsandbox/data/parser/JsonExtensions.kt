package com.iden.ussdsandbox.data.parser

import com.google.gson.JsonObject

/** Reads [key] as a trimmed string, or null when absent / JSON-null. */
internal fun JsonObject.optString(key: String): String? {
    if (!has(key) || get(key).isJsonNull) return null
    val el = get(key)
    return if (el.isJsonPrimitive) el.asString.trim() else el.toString()
}

/** Returns the first non-null string among [keys]. */
internal fun JsonObject.firstString(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { optString(it) }
