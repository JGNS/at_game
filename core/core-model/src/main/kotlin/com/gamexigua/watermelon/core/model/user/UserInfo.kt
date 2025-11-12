//package com.gamexigua.watermelon.core.model.user
//
//import android.os.Parcelable
//import androidx.annotation.Keep
//import com.squareup.moshi.Json
//import com.squareup.moshi.JsonClass
//import kotlinx.parcelize.Parcelize
//
//@Parcelize
//@JsonClass(generateAdapter = true)
//data class UserInfo(
//    @Json(name = "user_id")
//    val userId: String,
//    @Json(name = "nick_name")
//    val nickName: String,
//    @Json(name = "head_img")
//    val headImg: String,
//    val age: Int,
//    @Json(name = "bind_info")
//    val bindInfo: String,
//    val birthday: String,
//    @Json(name = "card")
//    val card: List<Card> = listOf(),
//    val channel: String,
//    val create_time: String,
//    val cy_count: Int,
//    val discount_amount: String,
//    val first_pay_time: String,
//    val free_indate: String,
//    @Json(name = "free_time")
//    val freeTime: Long,
//    @Json(name = "give_coin")
//    val giveCoin: Int,
//    val growth_value: Int,
//    val history_phone: String,
//    val id: Int,
//    val idcard: String,
//    @Json(name = "idcard_client")
//    val idCardClient: String,
//    val is_bind: Int,
//    val is_tmp: Int,
//    val kind: Int,
//    val login_time: String,
//    val lotto_count: Int,
//    @Json(name = "my_coin")
//    val myCoin: Int,
//    val name: String,
//    val new_pkg: Int,
//    @Json(name = "no_read_msg_count")
//    val noReadMsgCount: Int,
//    val node_count: Int,
//    val open_id: String,
//    val phone: String,
//    val platform: String,
//    val qq_num: String,
//    val register_ip: String,
//    val server_time: String,
//    val sex: String,
//    val sign: String,
//    val status: Int,
//    @Json(name = "used_coin")
//    val usedCoin: Int,
//    val used_give_coin: Int,
//    @Json(name = "user_type")
//    val userType: Int,
//    @Json(name = "vip_indate")
//    val vipInDate: String,
//    val vip_level: Int,
//    val vip_residue_time: Int,
//    @Json(name = "vip_time")
//    val vipTime: Int,
//    @Json(name = "vip_type")
//    val vipType: Int
//) : Parcelable {
//    // 获取用户付费的布卡币
//    fun getUserRemainingCoin(): Int {
//        return myCoin - usedCoin
//    }
//
//    // 付费用户
//    fun isPayUser(): Boolean {
//        return myCoin > giveCoin
//    }
//
//    fun getUserKind(): String {
//        return if (isPayUser()) {
//            UserKind.SVIP
//        } else {
//            UserKind.NORMAL
//        }
//    }
//
//    @Keep
//    @Parcelize
//    @JsonClass(generateAdapter = true)
//    data class Card(
//        @Json(name = "card_id")
//        val cardId: Int = 0,
//        @Json(name = "cdkey")
//        val cdkey: String = "",
//        @Json(name = "cost_gold_count")
//        val costGoldCount: Float = 0f,
//        @Json(name = "create_time")
//        val createTime: String = "",
//        @Json(name = "game_ids")
//        val gameIds: String = "",
//        @Json(name = "id")
//        val id: Int = 0,
//        @Json(name = "kind")
//        val kind: Int = 0,
//        @Json(name = "order_number")
//        val orderNumber: String = "",
//        @Json(name = "release_time")
//        val releaseTime: String = "",
//        @Json(name = "second_in_num")
//        val secondInNum: Int = 0,
//        @Json(name = "status")
//        val status: Int = 0,
//        @Json(name = "update_time")
//        val updateTime: String = "",
//        @Json(name = "used_second_in_num")
//        val usedSecondInNum: Int = 0,
//        @Json(name = "user_id")
//        val userId: String = "",
//        @Json(name = "valid_time")
//        val validTime: String = ""
//    ) : Parcelable
//}
//
//object UserKind {
//    const val SVIP = "svip"
//    const val NORMAL = "normal"
//}