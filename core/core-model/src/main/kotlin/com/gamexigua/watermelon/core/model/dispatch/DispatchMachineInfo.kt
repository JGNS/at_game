package com.gamexigua.watermelon.core.model.dispatch

import com.gamexigua.watermelon.core.model.game.ArchivesData
import com.squareup.moshi.JsonClass

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class DispatchMachineInfo(
    @Json(name = "android")
    val android: Int,
    @Json(name = "app_speed_addr")
    val appSpeedAddr: String,
    @Json(name = "app_speed_bak_addr")
    val appSpeedBakAddr: String,
    @Json(name = "belonging_area")
    val belongingArea: String,
    @Json(name = "Busy")
    val busy: Int,
    @Json(name = "chinamobile_bandwidth")
    val chinamobileBandwidth: Int,
    @Json(name = "chinatelecom_bandwidth")
    val chinatelecomBandwidth: Int,
    @Json(name = "chinaunicom_bandwidth")
    val chinaunicomBandwidth: Int,
    @Json(name = "config_id")
    val configId: Int,
    @Json(name = "coturn")
    val coturn: String,
    @Json(name = "dispatch_addr")
    val dispatchAddr: String,
    @Json(name = "easyplayer_game_switch")
    val easyplayerGameSwitch: Int,
    @Json(name = "id")
    val id: Int,
    @Json(name = "ios")
    val ios: Int,
    @Json(name = "isp_bandwidth_switch")
    val ispBandwidthSwitch: Int,
    @Json(name = "kaopuyun_switch")
    val kaopuyunSwitch: Int,
    @Json(name = "mac")
    val mac: Int,
    @Json(name = "machine_configuration")
    val machineConfiguration: Int,
    @Json(name = "machine_pattern")
    val machinePattern: Int,
    @Json(name = "mobile_game_switch")
    val mobileGameSwitch: Int,
    @Json(name = "name")
    val name: String,
    @Json(name = "other_bandwidth")
    val otherBandwidth: Int,
    @Json(name = "ott")
    val ott: Int,
    @Json(name = "ping_check")
    val pingCheck: String,
    @Json(name = "ping_host")
    val pingHost: String,
    @Json(name = "status")
    val status: Int,
    @Json(name = "supplier")
    val supplier: String,
    @Json(name = "support_isp")
    val supportIsp: List<String>,
    @Json(name = "support_region")
    val supportRegion: List<String>,
    @Json(name = "tecent_switch")
    val tecentSwitch: Int,
    @Json(name = "web")
    val web: Int,
    @Json(name = "webrtc_addr")
    val webrtcAddr: String,
    @Json(name = "webrtc_bak_addr")
    val webrtcBakAddr: String,
    @Json(name = "webrtcss_addr")
    val webrtcssAddr: String,
    @Json(name = "webrtcss_bak_addr")
    val webrtcssBakAddr: String,
    @Json(name = "windows")
    val windows: Int,
    @Json(name = "ws_addr")
    val wsAddr: String,
    @Json(name = "ws_bak_addr")
    val wsBakAddr: String,
    @Json(name = "wss_addr")
    val wssAddr: String,
    @Json(name = "wss_bak_addr")
    val wssBakAddr: String
) {
    override fun toString(): String {
        val build = Moshi.Builder().build()
        val adapter = build.adapter(DispatchMachineInfo::class.java)
        return adapter.toJson(this)
    }
}