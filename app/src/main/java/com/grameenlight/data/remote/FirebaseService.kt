package com.grameenlight.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.data.local.entity.StreetPole
import com.grameenlight.domain.LightStatus
import com.grameenlight.domain.RepairStatus
import com.grameenlight.domain.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseService @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun login(email: String, password: String) = auth.signInWithEmailAndPassword(email, password).await()

    suspend fun signup(email: String, password: String, role: UserRole) {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid.orEmpty()
        firestore.collection("users").document(uid).set(
            mapOf("email" to email, "role" to role.name, "createdAt" to System.currentTimeMillis())
        ).await()
    }

    fun observeComplaints(): Flow<List<Complaint>> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection("complaints")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val complaints = snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        Complaint(
                            complaintId = doc.id,
                            poleId = doc.getString("poleId").orEmpty(),
                            poleNumber = doc.getString("poleNumber").orEmpty(),
                            issue = LightStatus.valueOf(doc.getString("issue") ?: LightStatus.Fused.name),
                            status = RepairStatus.valueOf(doc.getString("status") ?: RepairStatus.Submitted.name),
                            reporterId = doc.getString("reporterId") ?: "firebase",
                            reporterName = doc.getString("reporterName") ?: "Village Citizen",
                            reportDate = doc.getLong("reportDate") ?: System.currentTimeMillis(),
                            assignedWorker = doc.getString("assignedWorker"),
                            notes = doc.getString("notes"),
                            isSynced = true
                        )
                    }.getOrNull()
                }
                trySend(complaints)
            }
        awaitClose { registration.remove() }
    }

    suspend fun syncComplaint(complaint: Complaint) {
        firestore.collection("complaints").document(complaint.complaintId).set(
            mapOf(
                "poleId" to complaint.poleId,
                "poleNumber" to complaint.poleNumber,
                "issue" to complaint.issue.name,
                "status" to complaint.status.name,
                "reporterId" to complaint.reporterId,
                "reporterName" to complaint.reporterName,
                "reportDate" to complaint.reportDate,
                "assignedWorker" to complaint.assignedWorker,
                "notes" to complaint.notes
            )
        ).await()
    }

    suspend fun updateComplaintStatus(complaintId: String, status: RepairStatus, worker: String?) {
        firestore.collection("complaints").document(complaintId).update(
            mapOf("status" to status.name, "assignedWorker" to worker)
        ).await()
    }

    suspend fun syncPole(pole: StreetPole) {
        firestore.collection("street_poles").document(pole.poleId).set(
            mapOf(
                "poleNumber" to pole.poleNumber,
                "wardName" to pole.wardName,
                "latitude" to pole.latitude,
                "longitude" to pole.longitude,
                "status" to pole.status.name,
                "lastUpdated" to pole.lastUpdated
            )
        ).await()
    }
}
