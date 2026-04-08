package com.example.screenshooter.model

sealed class UploadResult {
    data class Success(val response: String) : UploadResult()
    data class Failure(val error: String) : UploadResult()
}
