package com.gamexigua.watermelon.core.model.config

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ServerTimestamp(
    val api: String,
    val v: String,
    val data: ServerTimestampData,
)

@JsonClass(generateAdapter = true)
data class ServerTimestampData(
    @Json(name = "t")
    val time: String,
)