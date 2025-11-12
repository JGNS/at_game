package com.gamexigua.watermelon.core.model.config

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UseDetailData(
        @Json(name = "config_id")
        val configId: Int,
        @Json(name = "config_name")
        val configName: String,
        @Json(name = "connect_id")
        val connectId: String,
        @Json(name = "duration")
        val duration: String,
        @Json(name = "residue_coin")
        val residueCoin: Int,
        @Json(name = "time_value")
        val timeValue: Long,
        @Json(name = "used_coin")
        val usedCoin: Int,
        @Json(name = "user_id")
        val userId: String,
        @Json(name = "user_name")
        val userName: String,
        @Json(name = "used_cy_coin")
        val usedCyCoin: Int,
        @Json(name = "residue_cy_coin")
        val residueCyCoin: Int,
        @Json(name = "card_status")
        val cardStatus: Int,
        @Json(name = "vip_time")
        val vipTime: Int,
        @Json(name = "free_time")
        val freeTime: Long,
        @Json(name = "vip_residue_time")
        val vipResidueTime: Int,
        @Json(name = "user_charge2_is_use_coin")
        val userCharge2IsUseCoin: Int = 0
)
