package com.gamexigua.watermelon.core.model.config

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class TaskCenterOperate(
    @Json(name = "buy_card_is_get")
    val buyCardIsGet: Int,
    @Json(name = "buy_game_is_get")
    val buyGameIsGet: Int,
    @Json(name = "coin_gift_task_num")
    val coinGiftTaskNum: Int,
    @Json(name = "is_finish")
    val isFinish: Int,
)