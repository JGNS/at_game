package com.gamexigua.watermelon.core.model.config

import androidx.annotation.Keep
import com.squareup.moshi.JsonClass

@Keep
@JsonClass(generateAdapter = true)
data class TitleContext(
        val title: String,
        val context: String,
)