# 应用组件设计

## Android APK 客户端组件

### 1. MainActivity
- 职责：应用入口，承载 WebView 和悬浮提示框，管理截图开关
- 接口：启动/停止截图服务，接收服务器响应并更新 UI

### 2. WebViewManager
- 职责：管理 WebView 实例，配置 JavaScript/WebGL 支持，处理页面加载
- 接口：loadUrl(url)、captureScreenshot()、injectJavaScript(script)

### 3. ScreenshotManager
- 职责：定时截图调度，截图压缩，截图队列管理
- 接口：startCapture(intervalMs)、stopCapture()、captureOnce(): Bitmap

### 4. UploadRepository
- 职责：截图上传到服务器，处理重试逻辑，管理上传状态
- 接口：uploadScreenshot(bitmap): Flow<UploadResult>

### 5. OverlayView（悬浮提示框）
- 职责：在页面中上部展示半透明提示框，显示服务器返回的分析结果
- 接口：showResult(text)、hide()、show()、setCollapsed(collapsed)

### 6. SettingsRepository
- 职责：管理配置数据持久化（服务器地址、截图间隔、目标 URL）
- 接口：getSettings(): Settings、saveSettings(settings)

### 7. SettingsActivity
- 职责：配置页面 UI，允许用户修改服务器地址、截图间隔、目标 URL
- 接口：读取/保存 SettingsRepository

### 8. MainViewModel
- 职责：管理 MainActivity 的 UI 状态，协调各组件交互
- 接口：uiState: StateFlow<UiState>、toggleCapture()、onServerResponse(result)

---

## 服务端组件

### 9. ScreenshotController
- 职责：接收 APK 上传的截图，调用分析服务，返回结果
- 接口：POST /api/screenshot

### 10. AnalysisService（预留）
- 职责：分析截图内容，生成决策建议（具体 AI 逻辑由用户实现）
- 接口：analyze(imageBytes): AnalysisResult

### 11. ApiServer
- 职责：HTTP 服务器入口，路由管理，中间件配置
- 接口：启动服务、注册路由
