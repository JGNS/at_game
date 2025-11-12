package com.gamexigua.watermelon.core.model.game

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class KeyboardInfo(
    val id: Int,
    @field:Json(name = "create_time")
    val createTime: String,
    @field:Json(name = "hotkey_id")
    val hotkeyId: Int,
    @field:Json(name = "hotkey_name")
    val hotkeyName: String,
    val keyboard: String,
    @field:Json(name = "user_id")
    val userId: String,
    @field:Json(name = "is_top")
    val isTop: Int,
    @field:Json(name = "collect_count")
    val collectCount: Int
)

@JsonClass(generateAdapter = true)
data class Keyboard(
    val keyboard: String,
    val keyboardType: String
)