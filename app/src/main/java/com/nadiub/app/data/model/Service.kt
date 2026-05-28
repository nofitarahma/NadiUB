package com.nadiub.app.data.model

import com.google.gson.annotations.SerializedName

data class Service(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("umkm_id")
    val umkmId: String = "",

    @SerializedName("nama")
    val nama: String = "",

    @SerializedName("deskripsi")
    val deskripsi: String = ""
)