package com.iden.ussdsandbox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.iden.ussdsandbox.data.local.dao.MacroDao
import com.iden.ussdsandbox.data.local.dao.MockProfileDao
import com.iden.ussdsandbox.data.local.dao.TargetConfigDao
import com.iden.ussdsandbox.data.local.entity.MacroEntity
import com.iden.ussdsandbox.data.local.entity.MockProfileEntity
import com.iden.ussdsandbox.data.local.entity.TargetConfigEntity

@Database(
    entities = [
        TargetConfigEntity::class,
        MockProfileEntity::class,
        MacroEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class UssdDatabase : RoomDatabase() {
    abstract fun targetConfigDao(): TargetConfigDao
    abstract fun mockProfileDao(): MockProfileDao
    abstract fun macroDao(): MacroDao

    companion object {
        const val NAME = "ussd_sandbox.db"
    }
}
