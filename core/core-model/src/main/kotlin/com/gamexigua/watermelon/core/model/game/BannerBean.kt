package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Parcelize
@JsonClass(generateAdapter = true)
data class BannerBean(
    val bannerName: String,
    val jumpType: String,
    val gameID: String,
    val jumpUrl: String,
    val promoImage: String,
    val sort: Int
) : Parcelable

@Parcelize
@JsonClass(generateAdapter = true)
data class BannerListWrapper(
    val list: List<BannerBean>?
) : Parcelable
