package com.gamexigua.watermelon.core.model.config

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class UpdateInfo(
    @Json(name = "app_md5")
    val appMD5: String,
    @Json(name = "app_url")
    val appUrl: String,
    @Json(name = "app_version")
    val appVersion: Int,
    val describe: String,
    val name: String,
    @Json(name = "upgrade_flag")
    val upgradeFlag: Int,
)

@JsonClass(generateAdapter = true)
class AppList(
    @Json(name = "app")
    val app: List<UpdateInfo>,
    @Json(name = "app_latest")
    val appLatest: UpdateInfo,
)