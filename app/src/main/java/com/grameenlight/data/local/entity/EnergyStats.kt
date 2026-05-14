package com.grameenlight.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "energy_stats")
data class EnergyStats(
    @PrimaryKey val monthKey: String,
    val daytimeIssuesReported: Int,
    val estimatedKwhSaved: Double,
    val co2ReducedKg: Double,
    val monthlyComparisonPercent: Int
)
