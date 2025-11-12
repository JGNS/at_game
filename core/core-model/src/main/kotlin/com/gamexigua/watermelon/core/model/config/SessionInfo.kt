package com.gamexigua.watermelon.core.model.config

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SessionInfo(
        val code: Int,
        val message: String,
)