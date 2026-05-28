package com.nadiub.app.data.repository

import com.nadiub.app.data.model.Service
import com.nadiub.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ServiceRepository {

    private val api = RetrofitClient.instance

    fun getServicesByUmkmId(umkmId: String): Flow<Resource<List<Service>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getServicesByUmkmId(umkmId = "eq.$umkmId")
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal mengambil data layanan"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun insertService(service: Service): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.insertService(service)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal menambahkan layanan"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)
}