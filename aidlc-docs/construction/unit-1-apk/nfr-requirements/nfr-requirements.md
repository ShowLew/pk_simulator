# Unit-1 APK NFR 需求

## 性能
- 截图 + 压缩操作必须在后台线程执行，不阻塞主线程（UI 线程）
- 截图到上传完成的端到端延迟目标：< 2 秒（弱网除外）
- 内存：截图 Bitmap 使用后立即回收，避免 OOM

## 可靠性
- 上传失败不中断截图循环
- Foreground Service 保证 App 后台运行时截图不中断
- 网络断开时静默失败，恢复后自动继续

## 可扩展性
- 配置项通过 SettingsRepository 集中管理，方便后续增加新配置
- 网络层通过 Retrofit 接口定义，方便后续增加认证 Header

## 安全
- 服务器地址不硬编码
- 预留 HTTPS 支持（OkHttp 默认支持）
- 截图数据不本地持久化（内存中处理后直接上传）

## 可维护性
- MVVM 架构，UI 与业务逻辑分离
- Repository 模式，网络层可替换
- Kotlin Coroutines 统一异步处理
