package com.gamexigua.watermelon.core.network.interceptor

import android.util.Log
import com.gamexigua.watermelon.core.network.BuildConfig
import okhttp3.logging.HttpLoggingInterceptor

class HttpRequestInterceptor : HttpLoggingInterceptor.Logger {

    override fun log(message: String) {
        if (BuildConfig.HTTP_LOG_ENABLE) {
            // 获取当前请求的ID，如果存在则在日志中包含它
            val requestId = RequestIdInterceptor.getCurrentRequestId()
            val logMessage = if (requestId != null) {
                "[$requestId] $message"
            } else {
                message
            }
            Log.e("HttpRequestInterceptor", logMessage)
        }
    }
}