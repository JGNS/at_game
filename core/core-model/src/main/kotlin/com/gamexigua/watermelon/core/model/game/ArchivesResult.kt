package com.gamexigua.watermelon.core.model.game

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

/**
 * 这个是需要传给海马的存档信息，用于方便将存档传给3A
 */
@Keep
@JsonClass(generateAdapter = true)
data class ArchivesResult(
    @Json(name = "code")
    val code: Int = 0,
    @Json(name = "data")
    val data: ArchivesData? = null,
    @Json(name = "msg")
    val msg: String = ""
) {
    companion object {

        // 存档正在上传
        const val ARCHIVES_UPLOADING = 503
    }
}

@Keep
@JsonClass(generateAdapter = true)
data class ArchivesData(
    @Json(name = "list")
    val list: List<Archives>? = null,
    @Json(name = "target")
    val target: String = "hm",
    @Json(name = "code")
    val code: Int = 0
) {
    override fun toString(): String {
        val build = Moshi.Builder().build()
        val adapter = build.adapter(ArchivesData::class.java)
        return adapter.toJson(this)
    }
}

@Keep
@JsonClass(generateAdapter = true)
data class Archives(
    @Json(name = "cid")
    val cid: String = "",
    @Json(name = "downLoadUrl")
    val downLoadUrl: String = "",
    @Json(name = "createdTime")
    val createdTime: Long = 0L,
    @Json(name = "fileMD5")
    val fileMD5: String = "",
    @Json(name = "source")
    val source: String = "",
    @Json(name = "format")
    val format: String = ""
)