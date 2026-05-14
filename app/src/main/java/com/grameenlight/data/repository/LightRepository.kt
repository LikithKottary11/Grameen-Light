package com.grameenlight.data.repository

import com.grameenlight.data.local.SampleData
import com.grameenlight.data.local.dao.ComplaintDao
import com.grameenlight.data.local.dao.EnergyStatsDao
import com.grameenlight.data.local.dao.StreetPoleDao
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.data.remote.FirebaseService
import com.grameenlight.domain.LightStatus
import com.grameenlight.domain.RepairStatus
import com.grameenlight.utils.ComplaintIdGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LightRepository @Inject constructor(
    private val poleDao: StreetPoleDao,
    private val complaintDao: ComplaintDao,
    private val energyStatsDao: EnergyStatsDao,
    private val firebaseService: FirebaseService
) {
    val poles = poleDao.observePoles()
    val complaints = complaintDao.observeComplaints()
    val energyStats = energyStatsDao.observeStats()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            poleDao.upsertAll(SampleData.poles)
            energyStatsDao.upsertAll(SampleData.stats)
            firebaseService.observeComplaints()
                .catch { emit(emptyList()) }
                .collect { if (it.isNotEmpty()) complaintDao.upsertAll(it) }
        }
    }

    fun observeComplaint(complaintId: String): Flow<Complaint?> = complaintDao.observeComplaint(complaintId)

    suspend fun reportIssue(poleId: String, issue: LightStatus): String {
        val pole = poleDao.getPole(poleId) ?: SampleData.poles.first()
        val complaint = Complaint(
            complaintId = ComplaintIdGenerator.create(),
            poleId = pole.poleId,
            poleNumber = pole.poleNumber,
            issue = issue
        )
        complaintDao.upsert(complaint)
        syncPending()
        poleDao.upsert(pole.copy(status = if (issue == LightStatus.Working) LightStatus.Working else issue))
        return complaint.complaintId
    }

    suspend fun updateComplaint(complaintId: String, status: RepairStatus, worker: String?) {
        complaintDao.updateStatus(complaintId, status, worker)
        runCatching { firebaseService.updateComplaintStatus(complaintId, status, worker) }
        syncPending()
    }

    suspend fun syncPending() {
        complaintDao.pendingSync().forEach { complaint ->
            runCatching {
                firebaseService.syncComplaint(complaint)
                complaintDao.markSynced(complaint.complaintId)
            }
        }
    }
}
