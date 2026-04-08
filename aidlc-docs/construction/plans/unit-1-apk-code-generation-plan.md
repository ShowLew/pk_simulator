# Unit-1 APK 代码生成计划

## 代码位置
- 应用代码：`app/` （workspace root）
- 文档摘要：`aidlc-docs/construction/unit-1-apk/code/`

## 生成步骤

- [x] Step 1: 项目结构 & Gradle 配置
  - [x] 1.1 根目录 `settings.gradle.kts`
  - [x] 1.2 根目录 `build.gradle.kts`
  - [x] 1.3 `app/build.gradle.kts`
  - [x] 1.4 `app/src/main/AndroidManifest.xml`
  - [x] 1.5 `app/src/main/res/xml/network_security_config.xml`

- [x] Step 2: 数据模型
  - [x] 2.1 `app/src/main/java/com/example/screenshooter/model/Settings.kt`
  - [x] 2.2 `app/src/main/java/com/example/screenshooter/model/UploadResult.kt`
  - [x] 2.3 `app/src/main/java/com/example/screenshooter/model/ServerResponse.kt`
  - [x] 2.4 `app/src/main/java/com/example/screenshooter/model/UiState.kt`

- [x] Step 3: 网络层
  - [x] 3.1 `app/src/main/java/com/example/screenshooter/network/ApiService.kt`
  - [x] 3.2 `app/src/main/java/com/example/screenshooter/network/NetworkClient.kt`

- [x] Step 4: Repository 层
  - [x] 4.1 `app/src/main/java/com/example/screenshooter/repository/SettingsRepository.kt`
  - [x] 4.2 `app/src/main/java/com/example/screenshooter/repository/UploadRepository.kt`

- [x] Step 5: Manager 层
  - [x] 5.1 `app/src/main/java/com/example/screenshooter/manager/ScreenshotManager.kt`

- [x] Step 6: ViewModel
  - [x] 6.1 `app/src/main/java/com/example/screenshooter/viewmodel/MainViewModel.kt`

- [x] Step 7: Service
  - [x] 7.1 `app/src/main/java/com/example/screenshooter/service/CaptureService.kt`

- [x] Step 8: UI 布局
  - [x] 8.1 `app/src/main/res/layout/activity_main.xml`
  - [x] 8.2 `app/src/main/res/layout/activity_settings.xml`
  - [x] 8.3 `app/src/main/res/layout/view_overlay.xml`
  - [x] 8.4 `app/src/main/res/values/strings.xml`
  - [x] 8.5 `app/src/main/res/values/colors.xml`
  - [x] 8.6 `app/src/main/res/drawable/bg_overlay.xml`

- [x] Step 9: Activity
  - [x] 9.1 `app/src/main/java/com/example/screenshooter/ui/MainActivity.kt`
  - [x] 9.2 `app/src/main/java/com/example/screenshooter/ui/SettingsActivity.kt`
  - [x] 9.3 `app/src/main/java/com/example/screenshooter/ui/OverlayView.kt`

- [x] Step 10: Application 类
  - [x] 10.1 `app/src/main/java/com/example/screenshooter/App.kt`
