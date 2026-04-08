# Screenshooter

一个 Android APK，内嵌 WebView 加载 H5 或 Unity WebGL 游戏页面，定时截图并上传到你的服务器，将服务器返回的分析结果展示在页面顶部的悬浮提示框中。

---

## 功能

- WebView 全屏加载任意 H5 或 Unity WebGL 页面
- 定时截图（间隔可配置，默认 1.5 秒），JPEG 压缩后上传
- 服务器返回内容实时显示在页面顶部半透明悬浮框
- 手动开始 / 暂停截图上传
- Foreground Service 保证 App 切到后台时不中断
- 配置页面：服务器地址、目标网页 URL、截图间隔

---

## 环境要求

- Android Studio Hedgehog 或更新版本
- JDK 17
- Android 8.0+（API 26）设备或模拟器

---

## 快速开始

**1. 克隆项目**

```bash
git clone <your-repo-url>
cd screenshooter
```

**2. 用 Android Studio 打开**

File → Open → 选择项目根目录

**3. 构建并安装**

```bash
./gradlew installDebug
```

或直接在 Android Studio 点击 Run。

---

## 使用方法

**第一步：配置服务器**

打开 App，点击右下角「设置」按钮，填写：

| 字段 | 说明 | 示例 |
|------|------|------|
| 服务器地址 | 你的截图上传接口完整 URL | `http://192.168.1.100:8000/api/screenshot` |
| 目标网页 URL | 要加载的 H5 或 Unity WebGL 页面地址 | `https://your-game.com` |
| 截图间隔（毫秒） | 两次截图之间的间隔，500~10000 | `1500` |

**第二步：开始截图**

回到主页面，点击「开始截图」按钮，APK 开始定时截图并上传。

**第三步：查看结果**

服务器返回的分析内容会实时显示在页面顶部的半透明悬浮框中。点击右上角箭头可折叠/展开悬浮框。

---

## 服务器接口规范

APK 会向你配置的地址发送 `multipart/form-data` POST 请求：

```
POST <你配置的服务器地址>
Content-Type: multipart/form-data

字段名: image
文件名: screenshot.jpg
类型:   image/jpeg
```

服务器返回 JSON（推荐格式）：

```json
{
  "success": true,
  "result": "这里是你的分析结果文字",
  "timestamp": "2026-04-08T00:00:00Z"
}
```

APK 会优先读取 `result` 字段展示在悬浮框。如果服务器返回的不是 JSON，会直接把响应体原文展示出来。

---

## 项目结构

```
app/src/main/java/com/example/screenshooter/
├── model/              数据模型（Settings, UiState, UploadResult, ServerResponse）
├── repository/         数据层（SettingsRepository, UploadRepository）
├── manager/            截图管理（ScreenshotManager）
├── viewmodel/          MainViewModel（截图循环、状态管理）
├── service/            CaptureService（Foreground Service）
├── ui/                 MainActivity, SettingsActivity, OverlayView
└── App.kt              Application 入口
```

---

## 注意事项

- 开发阶段已开启 HTTP 明文传输（`network_security_config.xml`），生产环境建议改用 HTTPS
- 截图数据不会本地存储，直接在内存中压缩后上传
- App 重启后不会自动恢复截图，需手动点击开始
- Unity WebGL 页面需要设备支持 WebGL，部分低端机可能渲染异常
