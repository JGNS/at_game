package com.gamexigua.watermelon.core.model.dispatch

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 获取机器是否重连
 */
@JsonClass(generateAdapter = true)
data class CloudGameReconnectState(
        val action: String,
        @Json(name = "config_id")
        val configId: Int,
        @Json(name = "game_id")
        val gameId: Int,
        @Json(name = "is_cloud_game")
        val isCloudGame: Int,
        @Json(name = "room_id")
        val roomId: Int,
        @Json(name = "user_id")
        val userId: String,

        // 是否是挂机
        @Json(name = "is_hang_up")
        val isHangUp: Boolean,
)