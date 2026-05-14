package com.grameenlight.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.grameenlight.data.local.dao.ComplaintDao
import com.grameenlight.data.local.dao.EnergyStatsDao
import com.grameenlight.data.local.dao.StreetPoleDao
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.data.local.entity.EnergyStats
import com.grameenlight.data.local.entity.StreetPole
import com.grameenlight.data.local.entity.User

@Database(
    entities = [StreetPole::class, Complaint::class, User::class, EnergyStats::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class GrameenLightDatabase : RoomDatabase() {
    abstract fun streetPoleDao(): StreetPoleDao
    abstract fun complaintDao(): ComplaintDao
    abstract fun energyStatsDao(): EnergyStatsDao
}
