package com.iden.ussdsandbox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import com.iden.ussdsandbox.data.local.dao.MacroDao
import com.iden.ussdsandbox.data.local.entity.MacroEntity

@Database(
    entities = [MacroEntity::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class UssdDatabase : RoomDatabase() {
    abstract fun macroDao(): MacroDao

    companion object {
        const val NAME = "ussd_sandbox.db"

        /** v2 dropped saved endpoint/profile presets; macros are kept. */
        val MIGRATION_1_2 = Migration(1, 2) { db ->
            db.execSQL("DROP TABLE IF EXISTS target_configs")
            db.execSQL("DROP TABLE IF EXISTS mock_profiles")
        }
    }
}
