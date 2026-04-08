# 工作单元定义

## Unit-1：Android APK 客户端

### 概述
完整的 Android 应用，包含 WebView 内嵌浏览器、定时截图、上传、悬浮提示框和配置页面。

### 职责
- 加载并展示 H5 / Unity WebGL 页面（WebView）
- 定时截图 WebView 内容（1-2s 间隔）
- 压缩截图并上传到服务器
- 展示服务器返回的分析结果（悬浮提示框）
- 提供开始/暂停开关
- 提供配置页面（服务器地址、截图间隔、目标 URL）

### 技术栈
- 语言：Kotlin
- 最低 SDK：Android 8.0 (API 26)
- 目标 SDK：Android 14 (API 34)
- 架构：MVVM + Repository Pattern
- 异步：Kotlin Coroutines + Flow
- 网络：OkHttp + Retrofit
- 构建：Gradle (Kotlin DSL)

### 代码结构
```
app/
├── src/main/
│   ├── java/com/example/screenshooter/
│   │   ├── ui/
│   │   │   ├── MainActivity.kt
│   │   │   ├── SettingsActivity.kt
│   │   │   └── OverlayView.kt
│   │   ├── viewmodel/
│   │   │   └── MainViewModel.kt
│   │   ├── manager/
│   │   │   ├── WebViewManager.kt
│   │   │   └── ScreenshotManager.kt
│   │   ├── repository/
│   │   │   ├── UploadRepository.kt
│   │   │   └── SettingsRepository.kt
│   │   ├── service/
│   │   │   └── CaptureService.kt
│   │   ├── network/
│   │   │   └── ApiService.kt
│   │   └── model/
│   │       ├── Settings.kt
│   │       └── UploadResult.kt
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_main.xml
│   │   │   ├── activity_settings.xml
│   │   │   └── view_overlay.xml
│   │   └── values/
│   └── AndroidManifest.xml
├── build.gradle.kts
└── proguard-rules.pro
```

---

## Unit-2：服务端 API

### 概述
轻量级 HTTP 服务器，接收 APK 上传的截图，调用分析逻辑（预留），返回文字结果。

### 职责
- 提供 `POST /api/screenshot` 接口接收截图
- 调用 AI 分析模块（预留接口，用户自行实现）
- 返回分析结果 JSON
- 提供 `GET /health` 健康检查接口

### 技术栈
- 语言：Python 3.10+
- 框架：FastAPI
- 服务器：Uvicorn
- 依赖：fastapi, uvicorn, python-multipart, Pillow

### 代码结构
```
server/
├── main.py              # FastAPI 应用入口
├── routers/
│   └── screenshot.py    # 截图接收路由
├── services/
│   └── analysis.py      # AI 分析服务（预留）
├── models/
│   └── response.py      # 响应数据模型
├── requirements.txt
└── README.md
```
