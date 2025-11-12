package com.gamexigua.watermelon.core.model.user


import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@Keep
@JsonClass(generateAdapter = true)
data class UserCard(
    @Json(name = "active_id")
    val activeId: Int = 0,
    @Json(name = "buy_time")
    val buyTime: String = "",
    @Json(name = "card_id")
    val cardId: Int = 0,
    @Json(name = "card_status")
    val cardStatus: Int = 0,
    @Json(name = "cdkey")
    val cdkey: String = "",
    @Json(name = "cost_gold_count")
    val costGoldCount: Float = 0f,
    @Json(name = "create_time")
    val createTime: String = "",
    @Json(name = "detail")
    val detail: String = "",
    @Json(name = "game_ids")
    val gameIds: String = "",
    @Json(name = "game_names")
    val gameNames: String = "",
    @Json(name = "id")
    val id: Int = 0,
    @Json(name = "image")
    val image: String = "",
    @Json(name = "immediately_use")
    val immediatelyUse: Int = 0,
    @Json(name = "ios_product_id")
    val iosProductId: String = "",
    @Json(name = "is_delete")
    val isDelete: Int = 0,
    @Json(name = "kind")
    val kind: Int = 0,
    @Json(name = "name")
    val name: String = "",
    @Json(name = "origin_price")
    val originPrice: Int = 0,
    @Json(name = "produce_num")
    val produceNum: Int = 0,
    @Json(name = "release_time")
    val releaseTime: String = "",
    @Json(name = "second_in_num")
    val secondInNum: Int = 0,
    @Json(name = "status")
    val status: Int = 0,
    @Json(name = "up_status")
    val upStatus: Int = 0,
    @Json(name = "update_time")
    val updateTime: String = "",
    @Json(name = "use_day")
    val useDay: Int = 0,
    @Json(name = "use_max")
    val useMax: Int = 0,
    @Json(name = "use_num")
    val useNum: Int = 0,
    @Json(name = "user_id")
    val userId: String = "",
    @Json(name = "valid_day")
    val validDay: Int = 0,
    @Json(name = "valid_end")
    val validEnd: Int = 0,
    @Json(name = "valid_start")
    val validStart: Int = 0,
    @Json(name = "valid_time")
    val validTime: String = ""
)