# Unit-1 APK 领域实体

## Settings（配置）
```kotlin
data class Settings(
    val serverUrl: String = "",
    val intervalMs: Long = 1500L,
    val targetUrl: String = "about:blank"
)
```

## UploadResult（上传结果）
```kotlin
sealed class UploadResult {
    data class Success(val response: String) : UploadResult()
    data class Failure(val error: String) : UploadResult()
}
```

## UiState（UI 状态）
```kotlin
data class UiState(
    val isCapturing: Boolean = false,
    val overlayText: String = "",
    val overlayVisible: Boolean = true,
    val overlayCollapsed: Boolean = false,
    val statusMessage: String = ""
)
```

## ServerResponse（服务器响应）
```kotlin
data class ServerResponse(
    val success: Boolean,
    val result: String,
    val timestamp: String
)
```
