package com.grameenlight.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.data.local.entity.EnergyStats
import com.grameenlight.data.local.entity.StreetPole
import com.grameenlight.data.repository.LightRepository
import com.grameenlight.domain.LightStatus
import com.grameenlight.domain.RepairStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardState(
    val energySaved: Double = 0.0,
    val co2Reduction: Double = 0.0,
    val poles: List<StreetPole> = emptyList(),
    val complaints: List<Complaint> = emptyList(),
    val stats: List<EnergyStats> = emptyList()
) {
    val total = 50

    val fused = complaints.count {
        it.issue.label == "Fused" &&
                it.status != RepairStatus.Fixed
    }

    val burningDay = complaints.count {
        it.issue == LightStatus.BurningInDay &&
                it.status != RepairStatus.Fixed
    }
    val working = total - fused - burningDay
}

    @HiltViewModel
    class DashboardViewModel @Inject constructor(
        private val repository: LightRepository
    ) : ViewModel() {

        val state: StateFlow<DashboardState> = combine(
            repository.poles,
            repository.complaints,
            repository.energyStats
        ) { poles, complaints, stats ->

            val fixedBurning = complaints.count {
                it.issue == LightStatus.BurningInDay &&
                        it.status == RepairStatus.Fixed
            }

            val energySaved = fixedBurning * 1.2
            val co2Reduction = energySaved * 0.82

            DashboardState(
                poles = poles,
                complaints = complaints,
                stats = stats,
                energySaved = energySaved,
                co2Reduction = co2Reduction
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardState()
        )
    }