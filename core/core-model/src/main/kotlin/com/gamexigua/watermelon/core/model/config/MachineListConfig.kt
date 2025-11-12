package com.gamexigua.watermelon.core.model.config

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 存储各个分区的信息
 *
 * 比如云电脑区，云电脑隐藏区
 */
@Keep
@JsonClass(generateAdapter = true)
data class MachineListConfig(

        @Json(name = "id")
        val configId: Int,

        @Json(name = "vip_cost")
        val vipCost: Int,

        @Json(name = "normal_cost")
        val normalCost: Int,

        val name: String,

        @Json(name = "environment")
        val environment: Int,

        @Json(name = "home_intrd")
        val homeIntrd: String,

        @Json(name = "title_context")
        val titleContext: List<TitleContext>?,
)