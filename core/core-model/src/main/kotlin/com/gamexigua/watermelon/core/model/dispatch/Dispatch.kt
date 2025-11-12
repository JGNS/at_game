package com.gamexigua.watermelon.core.model.dispatch


import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DispatchList(
    @Json(name = "list")
    val list: List<Dispatch>,
    @Json(name = "page_count")
    val pageCount: Int,
    @Json(name = "total_count")
    val totalCount: Int
)

@JsonClass(generateAdapter = true)
data class Dispatch(
    @Json(name = "create_time")
    val createTime: String,
    @Json(name = "dispatch_addr")
    val dispatchAddr: String,
    @Json(name = "dispatch_addr_bak")
    val dispatchAddrBak: String,
    @Json(name = "dispatch_addr_bak_wss")
    val dispatchAddrBakWss: String,
    @Json(name = "dispatch_addr_wss")
    val dispatchAddrWss: String,
    @Json(name = "fast_queue_dev_per")
    val fastQueueDevPer: Int,
    @Json(name = "id")
    val id: Int,
    @Json(name = "name")
    val name: String,
    @Json(name = "special_channel_dev_per")
    val specialChannelDevPer: Int,
    @Json(name = "status")
    val status: Int,
    @Json(name = "update_time")
    val updateTime: String,
    @Json(name = "vip_dev_per")
    val vipDevPer: Int
)