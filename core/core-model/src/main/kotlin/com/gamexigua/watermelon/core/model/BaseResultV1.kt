package com.gamexigua.watermelon.core.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BaseResultV1<T>(
    @field:Json(name = "code")
    val code: Int,
    @field:Json(name = "msg")
    val message: String,
    @field:Json(name = "info")
    val info: Any?,
    @field:Json(name = "data")
    val data: T?,
)

