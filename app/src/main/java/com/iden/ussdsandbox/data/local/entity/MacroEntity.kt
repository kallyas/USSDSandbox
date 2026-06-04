package com.iden.ussdsandbox.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A saved automation macro — a named deep-navigation pathway that auto-submits a
 * recorded keystroke sequence (e.g. "Check MoMo Balance" → 1 → 4 → 1 → PIN).
 */
@Entity(tableName = "macros")
data class MacroEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val serviceCode: String,
    /** Ordered keystrokes executed after the dial. */
    val steps: List<String>,
)
