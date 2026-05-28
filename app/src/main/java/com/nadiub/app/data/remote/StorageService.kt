package com.nadiub.app.data.remote

import com.nadiub.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.UUID

object StorageService {

    private val client = OkHttpClient()

    // Nama bucket yang sudah dibuat di Supabase
    private const val BUCKET_NAME = "images"

    suspend fun uploadImage(
        file: File,
        token: String,
        folder: String // "products" atau "profiles"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileName = "$folder/${UUID.randomUUID()}.jpg"
            val uploadUrl = "${BuildConfig.SUPABASE_URL}/storage/v1/object/$BUCKET_NAME/$fileName"

            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())

            val request = Request.Builder()
                .url(uploadUrl)
                .post(requestBody)
                .header("apikey", BuildConfig.SUPABASE_KEY)
                .header("Authorization", "Bearer $token")
                .header("Content-Type", "image/*")
                .build()

            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                // Buat public URL dari file yang sudah diupload
                val publicUrl =
                    "${BuildConfig.SUPABASE_URL}/storage/v1/object/public/$BUCKET_NAME/$fileName"
                Result.success(publicUrl)
            } else {
                Result.failure(
                    Exception("Upload gagal: ${response.code} ${response.message}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}