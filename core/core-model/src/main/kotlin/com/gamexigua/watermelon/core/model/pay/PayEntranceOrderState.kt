package com.gamexigua.watermelon.core.model.pay

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@Keep
@JsonClass(generateAdapter = true)
class PayEntranceOrderState(
    @field:Json(name = "is_paid_order")
    val isPaidOrder: Boolean
)