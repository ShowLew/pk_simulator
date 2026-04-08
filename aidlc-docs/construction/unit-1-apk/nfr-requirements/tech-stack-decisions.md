# Unit-1 APK 技术栈决策

| 技术点 | 选型 | 理由 |
|--------|------|------|
| 语言 | Kotlin | 用户指定，现代 Android 推荐 |
| 最低 SDK | API 26 (Android 8.0) | 用户指定 |
| 架构 | MVVM + Repository | Android 官方推荐，易测试易扩展 |
| 异步 | Kotlin Coroutines + Flow | 官方推荐，与 ViewModel 集成好 |
| 网络 | OkHttp + Retrofit | 业界标准，支持重试/超时配置 |
| JSON 解析 | Gson 或 Moshi | 轻量，与 Retrofit 集成 |
| 依赖注入 | 手动 DI（初期）| 个人项目无需 Hilt，保持简单 |
| 构建 | Gradle Kotlin DSL | 现代 Android 标准 |
| WebView | Android WebView | 系统内置，支持 WebGL |
