package com.iden.ussdsandbox.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A saved identity-spoofing profile: MSISDN, operator network code and shortcode. */
@Entity(tableName = "mock_profiles")
data class MockProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val msisdn: String,
    val networkCode: String,
    val serviceCode: String,
)
