package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class GameLibListResponse(
    val total: Int,
    val page: Int,
    val list: List<GameInfo>
) : Parcelable

@JsonClass(generateAdapter = true)
@Parcelize
data class GameInfo(
    val gameID: String,
    val atID: String,
    val name: String,
    val gameType: Int,
    val tags: List<String>,
    val keywords: String,
    val logo: String,
    val coverImage: String,
    val status: Int
) : Parcelable
