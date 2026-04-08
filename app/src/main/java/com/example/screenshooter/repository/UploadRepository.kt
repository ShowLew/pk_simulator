package com.example.screenshooter.repository

import com.example.screenshooter.model.ServerResponse
import com.example.screenshooter.model.UploadResult
import com.google.gson.Gson
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class UploadRepository {

    private val maxRetries = 3
    private val retryDelayMs = 500L
    private val gson = Gson()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    /**
     * 将截图上传到用户配置的服务器地址（完整 URL）。
     * 服务器需返回 JSON：{ "success": true/false, "result": "...", "timestamp": "..." }
     */
    suspend fun uploadScreenshot(imageBytes: ByteArray, serverUrl: String): UploadResult {
        if (serverUrl.isBlank()) {
            return UploadResult.Failure("服务器地址未配置")
        }

        val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("image", "screenshot.jpg", requestBody)
            .build()

        repeat(maxRetries) { attempt ->
            try {
                val request = Request.Builder()
                    .url(serverUrl)
                    .post(multipartBody)
                    .build()

                val response = httpClient.newCall(request).execute()
                val bodyString = response.body?.string() ?: ""

                return if (response.isSuccessful) {
                    // 尝试解析 JSON，失败则直接返回原始文字
                    val result = try {
                        gson.fromJson(bodyString, ServerResponse::class.java).result
                    } catch (e: Exception) {
                        bodyString
                    }
                    UploadResult.Success(result)
                } else {
                    UploadResult.Failure("服务器返回 ${response.code}: $bodyString")
                }
            } catch (e: Exception) {
                if (attempt < maxRetries - 1) {
                    delay(retryDelayMs * (attempt + 1))
                } else {
                    return UploadResult.Failure(e.message ?: "上传失败")
                }
            }
        }
        return UploadResult.Failure("上传失败，已重试 $maxRetries 次")
    }
}
