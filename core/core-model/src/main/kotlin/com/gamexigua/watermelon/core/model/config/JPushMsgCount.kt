package com.gamexigua.watermelon.core.model.config

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class JPushMsgCount(
    @Json(name = "no_read_count")
    val noReadCount: Int
)