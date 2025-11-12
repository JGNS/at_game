package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

// 外层响应
@Parcelize
@JsonClass(generateAdapter = true)
data class GameListResponse(
    val list: List<GameItem>
) : Parcelable

// 单个游戏条目
@Parcelize
@JsonClass(generateAdapter = true)
data class GameItem(
    val gameName: String,
    val gameID: String,
    val status: Int,
    val publishTime: Long,
    val coverImage: String,
    val logo: String,
    val tags: List<String>?, // 注意 tags 是数组
    val sort: Int,
    val gameType: Int
) : Parcelable
