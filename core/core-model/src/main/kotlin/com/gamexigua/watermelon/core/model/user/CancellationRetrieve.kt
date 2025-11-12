package com.gamexigua.watermelon.core.model.user

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 账号注销
 */
@JsonClass(generateAdapter = true)
class CancellationRetrieve(
    @field:Json(name = "is_exists")
    val isExists: Boolean
)