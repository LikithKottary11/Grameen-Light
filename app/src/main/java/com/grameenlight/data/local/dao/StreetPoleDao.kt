package com.grameenlight.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.grameenlight.data.local.entity.StreetPole
import kotlinx.coroutines.flow.Flow

@Dao
interface StreetPoleDao {
    @Query("SELECT * FROM street_poles ORDER BY poleNumber")
    fun observePoles(): Flow<List<StreetPole>>

    @Query("SELECT * FROM street_poles WHERE poleId = :poleId LIMIT 1")
    suspend fun getPole(poleId: String): StreetPole?

    @Upsert
    suspend fun upsertAll(poles: List<StreetPole>)

    @Upsert
    suspend fun upsert(pole: StreetPole)
}
