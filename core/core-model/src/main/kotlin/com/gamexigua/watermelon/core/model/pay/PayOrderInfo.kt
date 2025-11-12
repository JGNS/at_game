package com.gamexigua.watermelon.core.model.pay

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class PayOrderInfo(
    @field:Json(name = "id")
    val id: Long,
    @field:Json(name = "order_number")
    val orderNumber: String,
    @field:Json(name = "product_price")
    val productPrice: Double,
    @field:Json(name = "product_name")
    val productName: String,
    @field:Json(name = "terminal")
    val terminal: String,
    @field:Json(name = "order_status")
    val orderStatus: Int,
    @field:Json(name = "user_id")
    val userId: String,
    @field:Json(name = "user_phone")
    val userPhone: String,
)