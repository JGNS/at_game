package com.gamexigua.watermelon.core.model.dispatch

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LogoutRemoteBean(
        val code: Int,
        val message: String,
)