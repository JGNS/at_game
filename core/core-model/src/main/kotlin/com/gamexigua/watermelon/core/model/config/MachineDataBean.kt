package com.gamexigua.watermelon.core.model.config

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@Keep
@JsonClass(generateAdapter = true)
data class MachineDataBean(
        @Json(name = "config_id")
        val configId: Int,
        val name: String,
        val status: Int,
        @Json(name = "room_list")
        val roomList: MutableList<ServerListBean>,
        @Json(name = "config")
        val configInfo: MachineListConfig,
)

