package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
class AdminParamsConfig(
    val key: String,
    val value: Int
) {
    override fun toString(): String {
        val build = Moshi.Builder().build()
        val adapter = build.adapter(AdminParamsConfig::class.java)
        return adapter.toJson(this)
    }
}
