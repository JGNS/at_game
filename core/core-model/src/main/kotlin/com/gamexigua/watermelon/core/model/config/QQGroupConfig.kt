package com.gamexigua.watermelon.core.model.config

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class QQGroupConfig(
    @Json(name = "qq_group_qrcode")
    val qqGroupQRCode: String,
    @Json(name = "qq_group_number")
    val qqGroupNumber: String,
    @Json(name = "qq_group_key")
    val qqGroupKey: String,
    @Json(name = "dialog_state")
    val dialogState: Int
)