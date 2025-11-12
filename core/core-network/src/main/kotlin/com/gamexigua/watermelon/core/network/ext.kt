package com.gamexigua.watermelon.core.network

import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

fun JSONObject.toRequestBody(toMediaTypeOrNull: MediaType?): RequestBody {
    return toString().toRequestBody("application/json".toMediaTypeOrNull())
}