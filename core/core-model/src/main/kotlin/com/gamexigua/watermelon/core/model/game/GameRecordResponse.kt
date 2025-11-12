package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Parcelize
@JsonClass(generateAdapter = true)
data class GameRecordResponse(
    val total: Int?,
    val page: Int?,
    val list: List<GameRecord>?
) : Parcelable

@Parcelize
@JsonClass(generateAdapter = true)
data class GameRecord(
    val token: String,
    val gameID: String,
    val name: String,
    val tags: List<String>,
    val coverImage: String,
    val startTime: Long,
    val stopTime: Long,
    val duration: Long
) : Parcelable
