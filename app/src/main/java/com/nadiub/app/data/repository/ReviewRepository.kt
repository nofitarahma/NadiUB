package com.nadiub.app.data.repository

import com.nadiub.app.data.model.Review
import com.nadiub.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ReviewRepository {

    private val api = RetrofitClient.instance

    fun getReviewsByUmkmId(umkmId: String): Flow<Resource<List<Review>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getReviewsByUmkmId(umkmId = "eq.$umkmId")
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal mengambil data ulasan"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)

    fun insertReview(review: Review): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.insertReview(review)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(response.message() ?: "Gagal menambahkan ulasan"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
        }
    }.flowOn(Dispatchers.IO)
}