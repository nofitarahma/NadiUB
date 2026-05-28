package com.nadiub.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("nama")
    val nama: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("foto")
    val foto: String? = null
)