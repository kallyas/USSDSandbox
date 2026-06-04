package com.iden.ussdsandbox.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A saved target endpoint + the protocol it speaks. */
@Entity(tableName = "target_configs")
data class TargetConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    /** [com.iden.ussdsandbox.domain.model.ProtocolStrategy] name. */
    val strategy: String,
)
