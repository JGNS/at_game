package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Parcelize
@JsonClass(generateAdapter = true)
class HotGames(
    val total: Int,
    val page: Int,
    val list: List<HotGameBean>
) : Parcelable

@JsonClass(generateAdapter = true)
@Parcelize
data class HotGameBean(
    val gameID: String,
    val atID: String,
    val name: String,
    val gameType: Int,
    val tags: List<String>?,       // 可能为 null
    val keywords: String,
    val logo: String,
    val coverImage: String,
    val status: Int
) : Parcelable