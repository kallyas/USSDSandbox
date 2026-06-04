package com.iden.ussdsandbox.data.local

import androidx.room.TypeConverter

/** Persists macro step lists as a single newline-delimited column. */
class Converters {

    @TypeConverter
    fun fromStepList(steps: List<String>): String = steps.joinToString(STEP_DELIMITER)

    @TypeConverter
    fun toStepList(raw: String): List<String> =
        if (raw.isEmpty()) emptyList() else raw.split(STEP_DELIMITER)

    private companion object {
        const val STEP_DELIMITER = "\n"
    }
}
