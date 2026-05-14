package com.grameenlight.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.domain.RepairStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY reportDate DESC")
    fun observeComplaints(): Flow<List<Complaint>>

    @Query("SELECT * FROM complaints WHERE complaintId = :complaintId LIMIT 1")
    fun observeComplaint(complaintId: String): Flow<Complaint?>

    @Query("SELECT * FROM complaints WHERE isSynced = 0")
    suspend fun pendingSync(): List<Complaint>

    @Query("UPDATE complaints SET isSynced = 1 WHERE complaintId = :complaintId")
    suspend fun markSynced(complaintId: String)

    @Query("UPDATE complaints SET status = :status, assignedWorker = :worker, isSynced = 0 WHERE complaintId = :complaintId")
    suspend fun updateStatus(complaintId: String, status: RepairStatus, worker: String?)

    @Upsert
    suspend fun upsert(complaint: Complaint)

    @Upsert
    suspend fun upsertAll(complaints: List<Complaint>)
}
