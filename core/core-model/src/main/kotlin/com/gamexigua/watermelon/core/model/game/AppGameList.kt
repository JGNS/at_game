package com.gamexigua.watermelon.core.model.game

import com.gamexigua.watermelon.core.model.Game
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AppGameList(
    @field:Json(name = "Games")
    val game: List<Game>?,
    @field:Json(name = "Count")
    val count: Int,
)