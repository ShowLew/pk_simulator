# Unit-1 APK 业务逻辑模型

## 核心业务流程

### 流程 1：截图上传循环
```
开始截图
  -> 等待 interval（1500ms 默认）
  -> 调用 WebViewManager.captureScreenshot()
  -> 若截图为 null，跳过本次
  -> 压缩 Bitmap（JPEG, quality=60）
  -> 调用 UploadRepository.uploadScreenshot(bytes)
  -> 成功：解析响应 JSON，提取 result 字段
  -> 更新 OverlayView 显示 result
  -> 失败：记录错误，不中断循环
  -> 回到等待
```

### 流程 2：用户开关控制
```
用户点击开始按钮
  -> MainViewModel.toggleCapture()
  -> isCapturing = true
  -> 启动 CaptureService（Foreground Service）
  -> 显示持久通知

用户点击暂停按钮
  -> MainViewModel.toggleCapture()
  -> isCapturing = false
  -> 停止 CaptureService
  -> 取消持久通知
```

### 流程 3：配置加载
```
App 启动
  -> SettingsRepository.getSettings()
  -> 读取 SharedPreferences
  -> 若无配置，使用默认值：
     serverUrl = ""（空，需用户配置）
     intervalMs = 1500
     targetUrl = "about:blank"
  -> WebViewManager.loadUrl(settings.targetUrl)
```

### 流程 4：悬浮提示框交互
```
服务器返回结果
  -> OverlayView.showResult(text)
  -> 提示框可见，显示文字

用户点击折叠按钮
  -> OverlayView.setCollapsed(true)
  -> 提示框收起，仅显示小图标

用户点击展开
  -> OverlayView.setCollapsed(false)
  -> 提示框展开
```

## 错误处理逻辑

| 场景 | 处理方式 |
|------|---------|
| 截图返回 null | 跳过本次上传，继续下一轮 |
| 网络超时（10s） | 重试最多 3 次，仍失败则记录日志 |
| 服务器返回非 200 | 显示错误提示，继续循环 |
| 服务器地址为空 | 提示用户去配置页面设置 |
| WebView 页面加载失败 | 显示错误页面，不影响截图功能 |
