package com.grameenlight.ui.common

data class UiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)
