package com.nadiub.app.data.repository

import android.util.Log
import com.nadiub.app.data.model.User
import com.nadiub.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ProfileRepository {

    private val api = RetrofitClient.instance

    fun getUserById(id: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            Log.d("ProfileRepository", "Fetching user dengan id: eq.$id")
            val response = api.getUserById(id = "eq.$id")
            Log.d("ProfileRepository", "Response code: ${response.code()}")
            Log.d("ProfileRepository", "Response body: ${response.body()}")
            Log.d("ProfileRepository", "Error body: ${response.errorBody()?.string()}")

            when {
                response.isSuccessful && !response.body().isNullOrEmpty() -> {
                    Log.d("ProfileRepository", "Berhasil: ${response.body()!![0]}")
                    emit(Resource.Success(response.body()!![0]))
                }
                response.isSuccessful && response.body().isNullOrEmpty() -> {
                    Log.e("ProfileRepository", "Response sukses tapi body kosong")
                    emit(Resource.Error("Data profil tidak ditemukan"))
                }
                else -> {
                    val errorBody = response.errorBody()?.string() ?: response.message()
                    Log.e("ProfileRepository", "Response gagal: $errorBody")
                    emit(Resource.Error(errorBody ?: "Gagal mengambil profil"))
                }
            }
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Exception: ${e.message}")
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun updateUser(id: String, user: User): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.updateUser(id = "eq.$id", user = user)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                val errorBody = response.errorBody()?.string() ?: response.message()
                Log.e("ProfileRepository", "updateUser gagal: $errorBody")
                emit(Resource.Error(errorBody ?: "Gagal memperbarui profil"))
            }
        } catch (e: Exception) {
            Log.e("ProfileRepository", "updateUser exception: ${e.message}")
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)
}