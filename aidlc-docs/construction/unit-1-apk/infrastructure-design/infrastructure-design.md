# Unit-1 APK 基础设施设计

## 构建环境
- Android Studio（最新稳定版）
- Gradle 8.x + Android Gradle Plugin 8.x
- JDK 17

## APK 签名
- Debug 构建：使用 debug keystore（开发测试用）
- Release 构建：需用户自行配置签名 keystore

## 权限配置（AndroidManifest.xml）
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

## 网络安全配置
- 开发阶段允许 HTTP（network_security_config.xml）
- 生产阶段建议切换 HTTPS

## 通知渠道（Android 8.0+）
- Channel ID: `screenshot_capture`
- Channel Name: 截图上传服务
- Importance: IMPORTANCE_LOW（静默通知，不打扰用户）

## 依赖版本（build.gradle.kts）
```kotlin
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
```
