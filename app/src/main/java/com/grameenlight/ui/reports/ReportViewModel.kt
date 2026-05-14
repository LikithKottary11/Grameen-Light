package com.grameenlight.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.data.local.entity.StreetPole
import com.grameenlight.data.repository.LightRepository
import com.grameenlight.domain.LightStatus
import com.grameenlight.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(private val repository: LightRepository) : ViewModel() {
    val poles: StateFlow<List<StreetPole>> = repository.poles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = kotlinx.coroutines.flow.MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun submit(poleId: String, issue: LightStatus) {
        viewModelScope.launch {
            _state.value = UiState(isLoading = true)
            runCatching { repository.reportIssue(poleId, issue) }
                .onSuccess { _state.value = UiState(message = "Complaint ID: $it") }
                .onFailure { _state.value = UiState(error = it.message ?: "Could not submit report") }
        }
    }
}
