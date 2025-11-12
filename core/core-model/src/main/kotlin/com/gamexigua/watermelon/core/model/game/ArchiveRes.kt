package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class ArchiveResResp(
    val Code: Int,
    val list: List<Archive>
) : Parcelable

@JsonClass(generateAdapter = true)
@Parcelize
data class Archive(
    val cid: String,
    val downLoadUrl: String,
    val createdTime: Long,
    val fileMD5: String,
    val source: String,
    val format: String,
    val productID: String,
    val updateTime: Long,
    val id: String,
    val duration: Int
) : Parcelable