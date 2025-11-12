package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QQLoginInfo(
    @Json(name = "openid")
    val openid: String,
    @Json(name = "access_token")
    val accessToken: String
)