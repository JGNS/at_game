package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class SystemMessage(
    @field:Json(name = "title") val title: String,
    @field:Json(name = "content") val content: String,
    @field:Json(name = "attribute") val attribute: String,
    @field:Json(name = "push_type") val pushType: Int,
    @field:Json(name = "push_time") val pushTime: String,
    @field:Json(name = "platform") val platform: String,
    @field:Json(name = "msg_type") val msgType: Int,
    @field:Json(name = "url") val url: String,
    @field:Json(name = "image_url") val imageUrl: String,
    @field:Json(name = "game_id") val gameId: Int,
    @field:Json(name = "game_name") val gameName: String,
    @field:Json(name = "alias") val alias: String,
    @field:Json(name = "describe") val describe: String,
    @field:Json(name = "user_icon") val userIcon: String,
    @field:Json(name = "praise_num") val praiseNum: Int,
    @field:Json(name = "is_read") val isRead: Int,
    @field:Json(name = "my_evaluate_id") val myEvaluateId: Int,
    @field:Json(name = "reply_content") val replyContent: String,
)