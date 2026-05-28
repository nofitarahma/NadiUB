package com.nadiub.app.data.repository

import com.nadiub.app.data.model.AuthRequest
import com.nadiub.app.data.model.AuthResponse
import com.nadiub.app.data.model.User
import com.nadiub.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val message: String) : Resource<T>()
    class Loading<T> : Resource<T>()
}

class AuthRepository {

    private val authApi = RetrofitClient.authInstance
    private val dataApi = RetrofitClient.instance

    fun login(email: String, password: String): Flow<Resource<AuthResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = authApi.login(AuthRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                val errorBody = response.errorBody()?.string() ?: response.message()
                emit(Resource.Error(errorBody ?: "Login gagal"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun register(email: String, password: String): Flow<Resource<AuthResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = authApi.register(AuthRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                val errorBody = response.errorBody()?.string() ?: response.message()
                emit(Resource.Error(errorBody ?: "Registrasi gagal"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun insertUser(user: User): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = dataApi.insertUser(user)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                // Log error body agar kelihatan kenapa gagal
                val errorBody = response.errorBody()?.string() ?: response.message()
                android.util.Log.e("AuthRepository", "insertUser gagal: $errorBody")
                emit(Resource.Error(errorBody ?: "Gagal menyimpan data user"))
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "insertUser exception: ${e.message}")
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)
}