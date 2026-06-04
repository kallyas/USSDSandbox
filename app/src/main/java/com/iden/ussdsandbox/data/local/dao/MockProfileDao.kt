package com.iden.ussdsandbox.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iden.ussdsandbox.data.local.entity.MockProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MockProfileDao {

    @Query("SELECT * FROM mock_profiles ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<MockProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: MockProfileEntity): Long

    @Update
    suspend fun update(profile: MockProfileEntity)

    @Delete
    suspend fun delete(profile: MockProfileEntity)

    @Query("SELECT COUNT(*) FROM mock_profiles")
    suspend fun count(): Int
}
