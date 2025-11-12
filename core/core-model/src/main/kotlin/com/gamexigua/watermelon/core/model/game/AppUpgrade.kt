package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class AppUpgrade(
    val appType: String,
    val version: String,
    val downloadUrl: String,
    val content: String,
    val forceUpdate: Int
) : Parcelable