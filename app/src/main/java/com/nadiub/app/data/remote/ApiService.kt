package com.nadiub.app.data.remote

import com.nadiub.app.data.model.AuthRequest
import com.nadiub.app.data.model.AuthResponse
import com.nadiub.app.data.model.Product
import com.nadiub.app.data.model.Review
import com.nadiub.app.data.model.Service
import com.nadiub.app.data.model.Umkm
import com.nadiub.app.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // ==================== AUTH ====================

    @POST("token?grant_type=password")
    suspend fun login(
        @Body request: AuthRequest
    ): Response<AuthResponse>

    @POST("signup")
    suspend fun register(
        @Body request: AuthRequest
    ): Response<AuthResponse>

    // ==================== USERS ====================

    @GET("users")
    suspend fun getUserById(
        @Query("id") id: String,
        @Query("select") select: String = "*"
    ): Response<List<User>>

    @POST("users")
    suspend fun insertUser(
        @Body user: User,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    @PATCH("users")
    suspend fun updateUser(
        @Query("id") id: String,
        @Body user: User,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    // ==================== UMKM ====================

    @GET("umkm")
    suspend fun getAllUmkm(
        @Query("select") select: String = "*"
    ): Response<List<Umkm>>

    @GET("umkm")
    suspend fun getUmkmById(
        @Query("id") id: String,
        @Query("select") select: String = "*"
    ): Response<List<Umkm>>

    @POST("umkm")
    suspend fun insertUmkm(
        @Body umkm: Umkm,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    // ==================== PRODUCTS ====================

    @GET("products")
    suspend fun getProductsByUmkmId(
        @Query("umkm_id") umkmId: String,
        @Query("select") select: String = "*"
    ): Response<List<Product>>

    @POST("products")
    suspend fun insertProduct(
        @Body product: Product,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    // ==================== SERVICES ====================

    @GET("services")
    suspend fun getServicesByUmkmId(
        @Query("umkm_id") umkmId: String,
        @Query("select") select: String = "*"
    ): Response<List<Service>>

    @POST("services")
    suspend fun insertService(
        @Body service: Service,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    // ==================== REVIEWS ====================

    @GET("reviews")
    suspend fun getReviewsByUmkmId(
        @Query("umkm_id") umkmId: String,
        @Query("select") select: String = "*"
    ): Response<List<Review>>

    @POST("reviews")
    suspend fun insertReview(
        @Body review: Review,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>
}