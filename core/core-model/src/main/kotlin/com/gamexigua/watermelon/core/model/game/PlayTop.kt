package com.gamexigua.watermelon.core.model.game

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PlayTop(
    val count: Int,
    val data: List<PlayTopGame>
)

@JsonClass(generateAdapter = true)
data class PlayTopGame(
    @field:Json(name = "game_id")
    val gameId: Int,
    val name: String,
    @field:Json(name = "logo_url")
    val logoUrl: String,
    @field:Json(name = "svip")
    val svip: String = ""
)