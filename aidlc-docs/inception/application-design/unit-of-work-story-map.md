# 功能需求到工作单元映射

| 功能需求 | 工作单元 | 组件 |
|---------|---------|------|
| FR-01 WebView 内嵌浏览器 | Unit-1 APK | WebViewManager, MainActivity |
| FR-02 定时截图 | Unit-1 APK | ScreenshotManager, CaptureService |
| FR-03 截图上传 | Unit-1 APK + Unit-2 服务端 | UploadRepository ↔ ScreenshotController |
| FR-04 手动开关控制 | Unit-1 APK | MainActivity, MainViewModel |
| FR-05 AI 决策结果展示 | Unit-1 APK | OverlayView, MainViewModel |
| FR-06 服务端 API | Unit-2 服务端 | ScreenshotController, AnalysisService |
| FR-07 配置页面 | Unit-1 APK | SettingsActivity, SettingsRepository |
