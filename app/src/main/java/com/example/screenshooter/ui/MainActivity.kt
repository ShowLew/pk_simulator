package com.example.screenshooter.ui

import android.content.Intent
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.screenshooter.R
import com.example.screenshooter.databinding.ActivityMainBinding
import com.example.screenshooter.service.CaptureService
import com.example.screenshooter.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWebView()
        setupButtons()
        observeState()
    }

    private fun setupWebView() {
        val webView: WebView = binding.webView
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            // WebGL 支持
            setRenderPriority(WebSettings.RenderPriority.HIGH)
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        viewModel.setWebView(webView)

        // 加载目标 URL
        val targetUrl = viewModel.settings.value.targetUrl
        if (targetUrl.isNotBlank() && targetUrl != "about:blank") {
            webView.loadUrl(targetUrl)
        }
    }

    private fun setupButtons() {
        binding.btnToggleCapture.setOnClickListener {
            viewModel.toggleCapture()
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                // 更新按钮文字
                binding.btnToggleCapture.text = if (state.isCapturing) {
                    getString(R.string.btn_stop)
                } else {
                    getString(R.string.btn_start)
                }

                // 更新悬浮提示框
                if (state.overlayText.isNotBlank()) {
                    binding.overlayContainer.showResult(state.overlayText)
                }
                binding.overlayContainer.setCollapsed(state.overlayCollapsed)

                // 控制 Foreground Service
                if (state.isCapturing) {
                    startForegroundService(Intent(this@MainActivity, CaptureService::class.java))
                } else {
                    stopService(Intent(this@MainActivity, CaptureService::class.java))
                }
            }
        }

        // 设置变化时重新加载 URL
        lifecycleScope.launch {
            viewModel.settings.collect { settings ->
                if (settings.targetUrl.isNotBlank() && settings.targetUrl != "about:blank") {
                    binding.webView.loadUrl(settings.targetUrl)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 从设置页返回后刷新配置
        viewModel.loadSettings()
    }

    override fun onBackPressed() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
