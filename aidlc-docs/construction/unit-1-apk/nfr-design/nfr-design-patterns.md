# Unit-1 APK NFR 设计模式

## 异步模式：Coroutines + Flow
- ScreenshotManager 使用 `CoroutineScope(Dispatchers.IO)` 执行截图和上传
- MainViewModel 使用 `viewModelScope` 收集 Flow，更新 UI State
- 截图循环使用 `while(isActive)` + `delay(intervalMs)` 实现

## 后台保活：Foreground Service
- CaptureService 继承 `Service`，调用 `startForeground()` 显示持久通知
- 通过 `startService()` / `stopService()` 控制生命周期
- Android 8.0+ 必须使用 Foreground Service 保证后台运行

## 重试模式：指数退避（简化版）
```kotlin
repeat(3) { attempt ->
    val result = uploadScreenshot(bytes)
    if (result is Success) return result
    delay(500L * (attempt + 1))
}
```

## 内存管理：及时回收 Bitmap
```kotlin
val bitmap = captureScreenshot()
val bytes = compressBitmap(bitmap)
bitmap.recycle()  // 立即回收
upload(bytes)
```

## 配置模式：单例 Repository
- SettingsRepository 作为单例，全局共享配置
- 使用 SharedPreferences 持久化，读写同步
