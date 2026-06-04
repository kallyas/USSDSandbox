package com.iden.ussdsandbox.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iden.ussdsandbox.data.local.entity.TargetConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetConfigDao {

    @Query("SELECT * FROM target_configs ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<TargetConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: TargetConfigEntity): Long

    @Update
    suspend fun update(config: TargetConfigEntity)

    @Delete
    suspend fun delete(config: TargetConfigEntity)

    @Query("SELECT COUNT(*) FROM target_configs")
    suspend fun count(): Int
}
