package com.gamexigua.watermelon.core.model.login

import android.os.Parcelable
import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "accessToken")
    val accessToken: String,
    @Json(name = "refreshToken")
    val refreshToken: String,
    @Json(name = "expiresIn")
    val expiresIn: Long,
    @Json(name = "user")
    var user: UserInfo?,
    var deviceId: String? = null
) : Parcelable

@Keep
@Parcelize
@JsonClass(generateAdapter = true)
data class UserInfo(
    @Json(name = "userID")
    val userId: String?,
    @Json(name = "nickname")
    val nickname: String,
    @Json(name = "phone")
    val phone: String,
    @Json(name = "openID")
    val openID: String,
    @Json(name = "level")
    val level: Int,
    @Json(name = "duration")//分钟
    val duration: Int,
    @Json(name = "inviteCode")
    val inviteCode: String,
    @Json(name = "realName")
    val realName: String,
    @Json(name = "idCard")
    val idCard: String,
    @Json(name = "expires")//天卡过期时间,毫秒时间戳
    val expires: Long,
    @Json(name = "orders")
    val orders: Int,
    @Json(name = "channelCode")
    val channelCode: String,
    @Json(name = "avatar")
    val avatar: String? = null,
    @Json(name = "unionID")
    val unionID: String? = null,

    ) : Parcelable
//{"userID":"u90656db988422be","nickname":"时间仍在，是我们飞逝","phone":"","openID":"ohhnV6zMFi36o3vHf-6uX5b68-oM",
// "level":1,"duration":0,"inviteCode":"QDZZV6XV1AIG","realName":"","idCard":"","expires":0,"orders":0,"channelCode":"",
// "avatar":"https://thirdwx.qlogo.cn/mmopen/vi_32/PiajxSqBRaEI7VanY7p2xtJeIpd9ibiarYLlKAT1yUS9BrT8BibmuZjRFAEaM9eFX6cFibu9R2aJmzGTFibGx3vmkstjsztAwbk5ib3AcqHDicJicNYoxm06EtPkxsQ/132",
// "unionID":"on6DR68hkwhEi_XfHrlW02hsqTFM"}