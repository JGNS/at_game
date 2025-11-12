package com.gamexigua.watermelon.core.model.user

import com.gamexigua.watermelon.core.model.Game
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserRecentlyGame(
    @Json(name = "ID")
    val id: Int,
    @Json(name = "UserId")
    val userId: String,
    @Json(name = "GameId")
    val gameId: String,
    @Json(name = "Count")
    val count: String,
    @Json(name = "Mode")
    val mode: String,
    @Json(name = "Source")
    val source: String,
    @Json(name = "Game")
    val game: Game,
)