package com.gamexigua.watermelon.core.model.pay

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class PayDto(
    @field:Json(name = "noncestr")
    val noncestr: String,
    @field:Json(name = "order_no")
    val orderNumber: String,
    @field:Json(name = "param_id")
    val paramId: Int,
    @field:Json(name = "sign")
    val sign: String,
    @field:Json(name = "url")
    val url: String,
)