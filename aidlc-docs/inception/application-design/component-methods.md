# 组件方法签名

## Android APK 客户端

### WebViewManager
```kotlin
fun loadUrl(url: String)
fun captureScreenshot(): Bitmap?
fun setJavaScriptEnabled(enabled: Boolean)
fun setWebGLEnabled(enabled: Boolean)
fun onPageLoadComplete(callback: () -> Unit)
```

### ScreenshotManager
```kotlin
fun startCapture(intervalMs: Long = 1500)
fun stopCapture()
suspend fun captureOnce(): Bitmap?
fun compressBitmap(bitmap: Bitmap, quality: Int = 60): ByteArray
fun isCapturing(): Boolean
```

### UploadRepository
```kotlin
suspend fun uploadScreenshot(imageBytes: ByteArray): UploadResult
fun setServerUrl(url: String)
fun setTimeoutMs(timeout: Long)
// UploadResult: data class { success: Boolean, response: String?, error: String? }
```

### SettingsRepository
```kotlin
fun getSettings(): Settings
fun saveSettings(settings: Settings)
fun getServerUrl(): String
fun getIntervalMs(): Long
fun getTargetUrl(): String
// Settings: data class { serverUrl, intervalMs, targetUrl }
```

### OverlayView
```kotlin
fun showResult(text: String)
fun show()
fun hide()
fun setCollapsed(collapsed: Boolean)
fun isVisible(): Boolean
```

### MainViewModel
```kotlin
fun toggleCapture()
fun updateServerResponse(result: String)
fun loadSettings()
val uiState: StateFlow<UiState>
val isCapturing: StateFlow<Boolean>
val overlayText: StateFlow<String>
// UiState: data class { isCapturing, overlayText, statusMessage }
```

---

## 服务端 API

### ScreenshotController (Python FastAPI)
```python
async def receive_screenshot(file: UploadFile) -> AnalysisResponse
# AnalysisResponse: { success: bool, result: str, timestamp: str }
```

### AnalysisService（预留接口）
```python
async def analyze(image_bytes: bytes) -> str
# 默认实现返回占位文字，用户替换为实际 AI 逻辑
```
