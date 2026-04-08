package com.example.screenshooter.model

data class Settings(
    val serverUrl: String = "",
    val intervalMs: Long = 1500L,
    val targetUrl: String = "about:blank"
)
