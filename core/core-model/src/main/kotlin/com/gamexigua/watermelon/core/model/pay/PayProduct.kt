package com.gamexigua.watermelon.core.model.pay

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class PayProduct(
    @field:Json(name = "product_name")
    val productName: String,
    @field:Json(name = "product_price")
    val productPrice: Double,
    @field:Json(name = "order_no")
    val orderNumber: String,
)