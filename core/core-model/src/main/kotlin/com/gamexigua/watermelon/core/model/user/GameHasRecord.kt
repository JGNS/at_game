package com.gamexigua.watermelon.core.model.user


import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@Keep
@JsonClass(generateAdapter = true)
data class GameHasRecord(
    @Json(name = "has_record")
    val hasRecord: Boolean = false
)