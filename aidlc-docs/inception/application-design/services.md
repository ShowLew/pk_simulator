# 服务层设计

## Android APK 服务

### CaptureService（后台服务）
- 类型：Android Foreground Service（保证后台运行）
- 职责：在后台持续运行截图+上传循环，防止 App 切到后台时被系统杀死
- 通知：显示持久通知（"截图上传中..."）
- 与 MainViewModel 通过 Binder 或 BroadcastReceiver 通信

### NetworkService（封装层）
- 类型：Retrofit + OkHttp 单例
- 职责：统一管理 HTTP 请求配置（超时、重试、Base URL）
- 配置：10s 超时，失败自动重试 3 次

---

## 服务端服务

### FastAPI 应用（推荐）
- 框架：Python FastAPI
- 端口：8000（可配置）
- 路由：
  - `POST /api/screenshot` - 接收截图，返回分析结果
  - `GET /health` - 健康检查

### 替代方案：Node.js Express
- 框架：Express.js
- 端口：3000（可配置）
- 路由同上

---

## 服务交互时序

```
APK (前台)          CaptureService (后台)      服务器
    |                      |                     |
    |-- startService() --> |                     |
    |                      |-- captureLoop() --> |
    |                      |   (每 1-2 秒)       |
    |                      |-- POST /screenshot->|
    |                      |                     |-- analyze()
    |                      |<-- { result } ------|
    |<-- broadcast --------|                     |
    |-- updateOverlay()    |                     |
```
