package com.example.screenshooter.viewmodel

import android.app.Application
import android.webkit.WebView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.screenshooter.manager.ScreenshotManager
import com.example.screenshooter.model.Settings
import com.example.screenshooter.model.UiState
import com.example.screenshooter.model.UploadResult
import com.example.screenshooter.repository.SettingsRepository
import com.example.screenshooter.repository.UploadRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val uploadRepository = UploadRepository()
    private val screenshotManager = ScreenshotManager()

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _settings = MutableStateFlow(Settings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private var captureJob: Job? = null

    // WebView 引用（由 Activity 注入，弱引用避免内存泄漏）
    private var webViewRef: WebView? = null

    init {
        loadSettings()
    }

    fun setWebView(webView: WebView) {
        webViewRef = webView
    }

    fun loadSettings() {
        _settings.value = settingsRepository.getSettings()
    }

    fun toggleCapture() {
        if (_uiState.value.isCapturing) {
            stopCapture()
        } else {
            startCapture()
        }
    }

    private fun startCapture() {
        val serverUrl = _settings.value.serverUrl
        if (serverUrl.isBlank()) {
            _uiState.update { it.copy(statusMessage = "请先在设置中配置服务器地址") }
            return
        }

        _uiState.update { it.copy(isCapturing = true, statusMessage = "截图上传中...") }

        captureJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val currentSettings = _settings.value
                val webView = webViewRef

                if (webView != null) {
                    // 截图必须在主线程执行
                    val bitmap = withContext(Dispatchers.Main) {
                        screenshotManager.captureWebView(webView)
                    }

                    if (bitmap != null) {
                        val bytes = screenshotManager.compressBitmap(bitmap)
                        bitmap.recycle()

                        val result = uploadRepository.uploadScreenshot(bytes, currentSettings.serverUrl)
                        withContext(Dispatchers.Main) {
                            when (result) {
                                is UploadResult.Success -> updateOverlay(result.response)
                                is UploadResult.Failure -> { /* 静默失败，不中断循环 */ }
                            }
                        }
                    }
                }

                delay(currentSettings.intervalMs)
            }
        }
    }

    private fun stopCapture() {
        captureJob?.cancel()
        captureJob = null
        _uiState.update { it.copy(isCapturing = false, statusMessage = "已停止") }
    }

    private fun updateOverlay(text: String) {
        _uiState.update { it.copy(overlayText = text, overlayVisible = true) }
    }

    fun toggleOverlayCollapsed() {
        _uiState.update { it.copy(overlayCollapsed = !it.overlayCollapsed) }
    }

    fun saveSettings(settings: Settings) {
        settingsRepository.saveSettings(settings)
        _settings.value = settings
        // 若正在截图，重启以应用新配置
        if (_uiState.value.isCapturing) {
            stopCapture()
            startCapture()
        }
    }

    override fun onCleared() {
        super.onCleared()
        captureJob?.cancel()
        webViewRef = null
    }
}
