package com.grameenlight.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.data.repository.LightRepository
import com.grameenlight.domain.RepairStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(private val repository: LightRepository) : ViewModel() {
    val complaints: StateFlow<List<Complaint>> = repository.complaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun update(complaintId: String, status: RepairStatus, worker: String?) {
        viewModelScope.launch { repository.updateComplaint(complaintId, status, worker) }
    }
}
