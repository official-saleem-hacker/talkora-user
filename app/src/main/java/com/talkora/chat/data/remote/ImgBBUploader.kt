package com.talkora.chat.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File

object ImgBBUploader {
    private const val API_KEY = "4f38972579278a8ed030ea57fbddc6cd"
    private val client = OkHttpClient()

    suspend fun uploadImage(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("image", file.name, file.asRequestBody())
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload?key=$API_KEY")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            val json = JSONObject(responseBody)

            if (json.getBoolean("success")) {
                val url = json.getJSONObject("data").getString("url")
                Result.success(url)
            } else {
                Result.failure(Exception("ImgBB Upload Failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
