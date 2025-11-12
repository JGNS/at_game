package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WXAccessToken(
        @Json(name = "access_token")
        val accessToken: String,
        @Json(name = "expires_in")
        val expiresIn: Int,
        @Json(name = "refresh_token")
        val refreshToken: String,
        @Json(name = "openid")
        val openId: String,
        @Json(name = "scope")
        val scope: String,
        @Json(name = "unionid")
        val unionId: String,
)