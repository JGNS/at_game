package com.gamexigua.watermelon.core.model.pay

import android.os.Parcelable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
class PayEntranceAppBean(
    val id: Int,
    val position: Int,
    @field:Json(name = "pay_kind")
    val payKind: Int,
    @field:Json(name = "pay_url")
    var payUrl: String,
    val pay_picture_id: Int,
    val platform: String,
    val status: Int,
    @field:Json(name = "active_id")
    val activeId: Int,
    @field:Json(name = "pay_name")
    val payName: String,
    @field:Json(name = "channel_ids")
    val channelIds: String,
    @field:Json(name = "user_type")
    val userType: String,
    @field:Json(name = "primary_status")
    val primaryStatus: Int,
    val channel: String,
    @field:Json(name = "create_time")
    val createTime: String,
    @field:Json(name = "update_time")
    val updateTime: String,
    val url: String,
    val name: String,
    val sort: Int = 0
) : Parcelable