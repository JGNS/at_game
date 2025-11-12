package com.gamexigua.watermelon.core.model.user;

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class ContactResponse(
        val data: ContactData?
): Parcelable
@JsonClass(generateAdapter = true)
@Parcelize
data class ContactData(
        val qq: String?,
        val tel: String?,
        val wechat: String?,
        val company: String?,
        val beian: String?
): Parcelable
