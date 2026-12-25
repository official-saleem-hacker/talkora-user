package com.talkora.chat.data.remote

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object ImgBBUploader {
    private const val API_KEY = "4f38972579278a8ed030ea57fbddc6cd"
    private val client = OkHttpClient()

    suspend fun uploadImageFromUri(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(Exception("Cannot read image bytes"))

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "image",
                    "talkora_media_${System.currentTimeMillis()}.jpg",
                    bytes.toRequestBody("image/*".toMediaTypeOrNull())
                )
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload?key=$API_KEY")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val json = JSONObject(response.body?.string() ?: "")

            if (json.getBoolean("success")) {
                val directUrl = json.getJSONObject("data").getString("url")
                Result.success(directUrl)
            } else {
                Result.failure(Exception("ImgBB Upload Failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
