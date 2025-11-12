package com.gamexigua.watermelon.core.model.dispatch

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DispatchDevSuccessInfo(
    @Json(name = "app_speed_addr")
    val appSpeedAddress: String,
    @Json(name = "app_speed_bak_addr")
    val appSpeedBakAddress: String,
    @Json(name = "config_id")
    val configId: Int,
    @Json(name = "coturn")
    val coturn: String,
    @Json(name = "dc_type")
    val dcType: Int,
    @Json(name = "hostname")
    val hostname: String,
    @Json(name = "id")
    val id: Int,
    @Json(name = "webrtc_addr")
    val webrtcAddress: String,
    @Json(name = "webrtc_bak_addr")
    val webrtcBakAddress: String,
    @Json(name = "webrtcss_addr")
    val webrtcssAddress: String,
    @Json(name = "webrtcss_bak_addr")
    val webrtcssBakAddress: String,
    @Json(name = "ws_addr")
    val wsAddress: String,
    @Json(name = "ws_bak_addr")
    val wsBakAddress: String,
    @Json(name = "wss_addr")
    val wssAddress: String,
    @Json(name = "wss_bak_addr")
    val wssBakAddress: String
)