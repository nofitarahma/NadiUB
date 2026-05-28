package com.nadiub.app.data.repository

import com.nadiub.app.data.model.Umkm
import com.nadiub.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class UmkmRepository {

    private val api = RetrofitClient.instance

    fun getAllUmkm(): Flow<Resource<List<Umkm>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getAllUmkm()
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal mengambil data UMKM"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun getUmkmById(id: String): Flow<Resource<Umkm>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getUmkmById(id = "eq.$id")
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                emit(Resource.Success(response.body()!![0]))
            } else {
                emit(Resource.Error(response.message() ?: "UMKM tidak ditemukan"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun insertUmkm(umkm: Umkm): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.insertUmkm(umkm)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal menambahkan UMKM"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)
}