package com.grameenlight.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grameenlight.domain.LightStatus

@Entity(tableName = "street_poles")
data class StreetPole(
    @PrimaryKey val poleId: String,
    val poleNumber: String,
    val wardName: String,
    val latitude: Double,
    val longitude: Double,
    val status: LightStatus,
    val lastUpdated: Long = System.currentTimeMillis()
)
