package com.gamexigua.watermelon.core.network.interceptor

import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.manage.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class HeaderInterceptor @Inject constructor(private val tokenManage: TokenManager) : Interceptor {

    @Suppress("UselessCallOnNotNull")
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val newBuilder = request.newBuilder()
        newBuilder.addHeader("Content-type", "application/json; charset=utf-8")
        newBuilder.addHeader("Connection", "close")
        newBuilder.addHeader("X-App-Key", AppConstant.APP_KEY_OPEN)
        newBuilder.addHeader("X-Device-Id", Channel.getDefault().oaid)

        val host = request.url.host
        val url = request.url.toString()

        if (!host.isNullOrEmpty() && AppConstant.DOMIN_OPEN.isNotEmpty() && url.startsWith(AppConstant.DOMIN_OPEN)) {
            val token = tokenManage.getToken()
            if (!token.isNullOrEmpty()) {
                newBuilder.addHeader("token", token)
            }
        }

        return chain.proceed(newBuilder.build())
    }
}