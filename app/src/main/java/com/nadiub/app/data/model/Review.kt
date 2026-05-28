package com.nadiub.app.data.model

import com.google.gson.annotations.SerializedName

data class Review(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("umkm_id")
    val umkmId: String = "",

    @SerializedName("user_id")
    val userId: String = "",

    @SerializedName("rating")
    val rating: Int = 0,

    @SerializedName("komentar")
    val komentar: String = ""
)