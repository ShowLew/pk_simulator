# 组件依赖关系

## Android APK 依赖图

```
MainActivity
  ├── MainViewModel
  │     ├── ScreenshotManager
  │     │     └── WebViewManager (截图)
  │     ├── UploadRepository
  │     │     └── OkHttp (网络)
  │     └── SettingsRepository
  │           └── SharedPreferences
  ├── WebViewManager (UI 展示)
  └── OverlayView (UI 展示)

SettingsActivity
  └── SettingsRepository
```

## 数据流

```
用户点击开始
    |
    v
MainViewModel.toggleCapture()
    |
    v
ScreenshotManager.startCapture()
    |  (定时触发)
    v
WebViewManager.captureScreenshot() --> Bitmap
    |
    v
ScreenshotManager.compressBitmap() --> ByteArray
    |
    v
UploadRepository.uploadScreenshot() --> UploadResult
    |
    v
MainViewModel.updateServerResponse()
    |
    v
OverlayView.showResult()
```

## 服务端数据流

```
APK POST /api/screenshot (multipart image)
    |
    v
ScreenshotController.receive_screenshot()
    |
    v
AnalysisService.analyze() [用户实现 AI 逻辑]
    |
    v
返回 JSON { success, result, timestamp }
    |
    v
APK OverlayView 展示 result
```

## 依赖矩阵

| 组件 | 依赖 |
|------|------|
| MainActivity | MainViewModel, WebViewManager, OverlayView |
| MainViewModel | ScreenshotManager, UploadRepository, SettingsRepository |
| ScreenshotManager | WebViewManager |
| UploadRepository | OkHttp, SettingsRepository |
| SettingsActivity | SettingsRepository |
| OverlayView | 无（纯 UI） |
