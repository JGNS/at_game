package com.gamexigua.watermelon.core.model.login

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Login(
    @Json(name = "first_login")
    val firstLogin: Float,
    val token: String,
    @Json(name = "user_id")
    val userId: String,
)