package com.gamexigua.watermelon.core.model.pay

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class ListChargeOrderState(
    @field:Json(name = "status")
    val status: Int,
)