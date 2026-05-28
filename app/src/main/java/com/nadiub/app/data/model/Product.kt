package com.nadiub.app.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("umkm_id")
    val umkmId: String = "",

    @SerializedName("nama")
    val nama: String = "",

    @SerializedName("harga")
    val harga: Int = 0,

    @SerializedName("foto")
    val foto: String? = null
)