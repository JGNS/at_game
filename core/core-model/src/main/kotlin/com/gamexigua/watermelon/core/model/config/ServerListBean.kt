package com.gamexigua.watermelon.core.model.config

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.IgnoredOnParcel

/**
 * 分区信息 比如华南，华东，华北 华西
 */
@Keep
@JsonClass(generateAdapter = true)
data class ServerListBean(

        val id: Int,

        val name: String,

        @Json(name = "room_ip")
        val roomIp: List<String>?,

        val status: Int,

        var app_link_ip: String,

        @Json(name = "busy")
        var busy: Int,

        @Json(name = "webrtc_addr")
        var webrtcAddress: String,

        @Json(name = "ws_addr")
        var wsAddress: String,

        @Json(name = "supplier")
        var supplier: String,

        @Json(name = "wss_addr")
        var wssAddress: String,

        @Json(name = "webrtc_bak_addr")
        var webrtcBakAddress: String,

        @Json(name = "ws_bak_addr")
        var wsBakAddress: String,

        @Json(name = "wss_bak_addr")
        var wssBakAddress: String,

        @Json(name = "tecent_switch")
        var tecentSwitch: Int,

        @Json(name = "mobile_game_switch")
        var mobileGameSwitch: Int,

        @Json(name = "app_speed_addr")
        var appSpeedAddress: String,

        @Json(name = "app_speed_bak_addr")
        var appSpeedBackAddress: String,

        /**
         * 为了腾讯云机房加入到云电脑模块中，同时进入调度中心
         * tencentCloudKey 腾讯云游戏id
         */
        @Json(name = "tencent_cloud_key")
        val tencentCloudKey: String = "",

        @Json(name = "tencent_cloud_group")
        val tencentCloudGroup: String = "",

        val coturn: String = "",

        @Json(name = "custom_field")
        val customField: String = "",

        @Json(name = "easyplayer_game_switch")
        val easyPlayerGameSwitch: Int,

        @Json(name = "kaopuyun_switch")
        val kaoPuYunSwitch: Int,

        @Json(name = "kaopuyun_channel_id")
        val kaoPuYunChannelId: String? = "",
) {

    var pingValue = 0.0f

    var isReconnect = false

    var isCloudGame = false

    /**
     * 对用区的id，比如云电脑区，云电脑隐藏区
     */
    var configId = 0
}