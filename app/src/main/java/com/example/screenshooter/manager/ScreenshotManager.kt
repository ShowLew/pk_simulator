package com.example.screenshooter.manager

import android.graphics.Bitmap
import android.webkit.WebView
import java.io.ByteArrayOutputStream

class ScreenshotManager {

    /**
     * 截取 WebView 当前画面，返回 Bitmap。
     * 必须在主线程调用。
     */
    fun captureWebView(webView: WebView): Bitmap? {
        return try {
            // 启用 WebView 绘图缓存（API 26+ 仍可用，但推荐直接 draw）
            val bitmap = Bitmap.createBitmap(webView.width, webView.height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            webView.draw(canvas)
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 压缩 Bitmap 为 JPEG 字节数组。
     * quality: 0-100，默认 60（中等质量）
     */
    fun compressBitmap(bitmap: Bitmap, quality: Int = 60): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        val bytes = stream.toByteArray()

        // 若压缩后仍超过 500KB，降低质量重试
        if (bytes.size > 500 * 1024) {
            val retryStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 40, retryStream)
            return retryStream.toByteArray()
        }
        return bytes
    }
}
