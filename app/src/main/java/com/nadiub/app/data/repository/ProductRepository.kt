package com.nadiub.app.data.repository

import com.nadiub.app.data.model.Product
import com.nadiub.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ProductRepository {

    private val api = RetrofitClient.instance

    fun getProductsByUmkmId(umkmId: String): Flow<Resource<List<Product>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getProductsByUmkmId(umkmId = "eq.$umkmId")
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal mengambil data produk"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun insertProduct(product: Product): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.insertProduct(product)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal menambahkan produk"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)
}