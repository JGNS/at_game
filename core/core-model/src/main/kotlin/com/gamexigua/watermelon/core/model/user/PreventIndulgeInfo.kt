package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

/**
 * 实名认证开关信息
 *
 * {
 *     "code": 0,
 *     "msg": "SUCCESS",
 *     "info": "",
 *     "data": [
 *         {
 *             "id": 6,
 *             "platform": "android",
 *             "status": 2,
 *             "indulge_type": 3,
 *             "ca_type": 1,
 *             "primary_status": 1,
 *             "channel": "",
 *             "create_time": "2021-09-23T14:20:23+08:00",
 *             "update_time": "2023-08-14T10:21:18+08:00",
 *             "start_up_type": 0
 *         }
 *     ]
 * }
 */
@JsonClass(generateAdapter = true)
class PreventIndulgeInfo(
    @field:Json(name = "id")
    val id: Long,
    val platform: String,

    // 防沉迷开关 1-开启; 2-关闭;
    val status: Int,

    // 防沉迷系统类型
    // 1. App启动实名认证
    // 2. App启动实名认证 + 点击秒玩实名认证
    // 3. App启动实名认证 + 点击秒玩实名认证 + 年龄限制
    // 4. 启动游戏实名认证
    @field:Json(name = "indulge_type")
    val indulgeType: Int,

    // 实名认证  1-身份证姓名; 2-身份证姓名人脸
    @field:Json(name = "ca_type")
    val caType: Int,
    @field:Json(name = "primary_status")
    val primaryStatus: Int,
    val channel: String,
    @field:Json(name = "create_time")
    val createTime: String,
    @field:Json(name = "update_time")
    val updateTime: String,
    @field:Json(name = "start_up_type")
    val startUpType: Int,
) {
    override fun toString(): String {
        val build = Moshi.Builder().build()
        val adapter = build.adapter(PreventIndulgeInfo::class.java)
        return adapter.toJson(this)
    }
}