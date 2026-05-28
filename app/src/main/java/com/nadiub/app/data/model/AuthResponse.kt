package com.nadiub.app.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String = "",

    @SerializedName("user")
    val user: AuthUser = AuthUser()
)

data class AuthUser(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("email")
    val email: String = ""
)