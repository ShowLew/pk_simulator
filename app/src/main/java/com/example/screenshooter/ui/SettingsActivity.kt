package com.example.screenshooter.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.screenshooter.databinding.ActivitySettingsBinding
import com.example.screenshooter.model.Settings
import com.example.screenshooter.viewmodel.MainViewModel

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            title = "设置"
            setDisplayHomeAsUpEnabled(true)
        }

        loadCurrentSettings()
        setupSaveButton()
    }

    private fun loadCurrentSettings() {
        val settings = viewModel.settings.value
        binding.etServerUrl.setText(settings.serverUrl)
        binding.etTargetUrl.setText(settings.targetUrl)
        binding.etIntervalMs.setText(settings.intervalMs.toString())
    }

    private fun setupSaveButton() {
        binding.btnSaveSettings.setOnClickListener {
            val serverUrl = binding.etServerUrl.text?.toString()?.trim() ?: ""
            val targetUrl = binding.etTargetUrl.text?.toString()?.trim() ?: "about:blank"
            val intervalText = binding.etIntervalMs.text?.toString()?.trim() ?: "1500"

            // 验证服务器地址格式
            if (serverUrl.isNotBlank() && !serverUrl.startsWith("http://") && !serverUrl.startsWith("https://")) {
                Toast.makeText(this, "服务器地址必须以 http:// 或 https:// 开头", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 验证间隔范围
            val intervalMs = intervalText.toLongOrNull() ?: 1500L
            if (intervalMs < 500 || intervalMs > 10000) {
                Toast.makeText(this, "截图间隔必须在 500ms ~ 10000ms 之间", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.saveSettings(Settings(serverUrl, intervalMs, targetUrl))
            Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
