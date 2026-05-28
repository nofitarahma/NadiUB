package com.nadiub.app.data.model

import com.google.gson.annotations.SerializedName

data class Umkm(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("nama")
    val nama: String = "",

    @SerializedName("kategori")
    val kategori: String = "",

    @SerializedName("alamat")
    val alamat: String = "",

    @SerializedName("jam_buka")
    val jamBuka: String = "",

    @SerializedName("foto")
    val foto: String? = null
)