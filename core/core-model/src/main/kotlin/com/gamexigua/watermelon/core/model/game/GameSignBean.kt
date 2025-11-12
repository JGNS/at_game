package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class GameSignBean(
    val info: SignInfo
) : Parcelable

@JsonClass(generateAdapter = true)
@Parcelize
data class SignInfo(
    val appID: String,
    var appendValue: String?,
    val businessGameId: String,
    val clientType: String,
    val gameID: String,
    val protoData: String,
    val sign: String,
    val signType: String,
    val timeStamp: String,
    val userInfo: String
) : Parcelable