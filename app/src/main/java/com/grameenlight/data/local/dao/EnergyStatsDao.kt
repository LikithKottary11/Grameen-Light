package com.grameenlight.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.grameenlight.data.local.entity.EnergyStats
import kotlinx.coroutines.flow.Flow

@Dao
interface EnergyStatsDao {
    @Query("SELECT * FROM energy_stats ORDER BY monthKey DESC")
    fun observeStats(): Flow<List<EnergyStats>>

    @Upsert
    suspend fun upsertAll(stats: List<EnergyStats>)
}
