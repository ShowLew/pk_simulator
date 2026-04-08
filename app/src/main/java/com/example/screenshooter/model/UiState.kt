package com.example.screenshooter.model

data class UiState(
    val isCapturing: Boolean = false,
    val overlayText: String = "",
    val overlayVisible: Boolean = true,
    val overlayCollapsed: Boolean = false,
    val statusMessage: String = ""
)
