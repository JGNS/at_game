package com.gamexigua.watermelon.core.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BaseResultV2<T>(
    @field:Json(name = "Code")
    val code: Int,
    @field:Json(name = "Message")
    val message: String,
    @field:Json(name = "Data")
    val data: T?,
)

