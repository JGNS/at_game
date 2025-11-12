package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class GameType(
    val tags: List<String>
): Parcelable