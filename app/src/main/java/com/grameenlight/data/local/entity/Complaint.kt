package com.grameenlight.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grameenlight.domain.LightStatus
import com.grameenlight.domain.RepairStatus

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey val complaintId: String,
    val poleId: String,
    val poleNumber: String,
    val issue: LightStatus,
    val status: RepairStatus = RepairStatus.Submitted,
    val reporterId: String = "offline-villager",
    val reporterName: String = "Village Citizen",
    val reportDate: Long = System.currentTimeMillis(),
    val assignedWorker: String? = null,
    val notes: String? = null,
    val isSynced: Boolean = false
)
