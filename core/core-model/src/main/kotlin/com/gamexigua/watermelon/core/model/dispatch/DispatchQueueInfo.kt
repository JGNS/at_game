package com.gamexigua.watermelon.core.model.dispatch

import android.os.Parcelable
import com.squareup.moshi.JsonClass

import com.squareup.moshi.Json
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class DispatchQueueInfo(
    @Json(name = "is_use_fast_queue_prop")
    val isUseFastQueueProp: Boolean,
    @Json(name = "last_user_wait_second")
    val lastUserWaitSecond: Int,
    @Json(name = "total_num")
    val totalNum: Int,
    @Json(name = "wait_fast_queue_num")
    val waitFastQueueNum: Int,
    @Json(name = "wait_num")
    val waitNum: Int,
    @Json(name = "wait_second")
    val waitSecond: Int,
    @Json(name = "wait_vip_num")
    val waitVipNum: Int
) : Parcelable