package com.gamexigua.watermelon.core.model.login

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class AppInfo(
    val appName: String?,
    val appType: String?,
    val appKey: String,
    val loginMethod: List<String>?,
    val paymentMethods: List<String>?,
    val status: Int,
    val logo: String,
    val wLogo: String
) : Parcelable
