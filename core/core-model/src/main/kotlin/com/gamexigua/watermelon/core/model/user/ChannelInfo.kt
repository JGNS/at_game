package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ChannelInfo(
    @Json(name = "channel_type")
    val channelType: String,
    @Json(name = "channel_parent")
    val channelParent: String,
    @Json(name = "is_user_charge2")
    val isUserCharge2: Int,
)