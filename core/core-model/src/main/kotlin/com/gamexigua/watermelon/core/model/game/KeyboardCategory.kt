package com.gamexigua.watermelon.core.model.game

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class KeyboardCategory(
    val id: Int,
    @field:Json(name = "detail_count")
    val detailCount: Int,
    @field:Json(name = "create_time")
    val createTime: String,
    val name: String,
    val sort: Int
)