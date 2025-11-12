package com.gamexigua.watermelon.channel

import android.annotation.SuppressLint
import com.blankj.utilcode.util.DeviceUtils
import com.blankj.utilcode.util.ThreadUtils
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.Locale
import kotlin.concurrent.thread

class ApiCallback {

    private val okHttpClient = OkHttpClient()
    private val apiCallbackUrl = "http://api-bs.dongyue66.cn/api/v1/cloud_pc/juliang_pay"

    // 发送激活消息
    fun activation(oaid: String, channel: String, token: String) {
        thread {
            val userIp = getUserIp()
            val activationParams = getPublicParams(oaid, channel).apply {
                put("kind", ReportAction.ACTIVATION)
                put("conv_value", 0)
                put("ip", userIp)
            }.toString()

            val requestBody = activationParams.toRequestBody("application/json;charset=utf-8".toMediaType())

            val request = Request
                .Builder()
                .url(apiCallbackUrl)
                .addHeader("token", token)
                .post(requestBody).build()

             okHttpClient.newCall(request).execute()
        }
    }

    fun register(oaid: String, channel: String, token: String) {
        thread {
            val userIp = getUserIp()
            val activationParams = getPublicParams(oaid, channel).apply {
                put("kind", ReportAction.REGISTER)
                put("conv_value", 0)
                put("ip", userIp)
            }.toString()

            val requestBody = activationParams.toRequestBody("application/json;charset=utf-8".toMediaType())

            val request = Request
                .Builder()
                .url(apiCallbackUrl)
                .addHeader("token", token)
                .post(requestBody).build()

            okHttpClient.newCall(request).execute()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getPublicParams(oaid: String, channel: String): JSONObject {
        val macAddress = DeviceUtils.getMacAddress().toLowerCase(Locale.ROOT)
        // val encryptMacAddressMd5 = EncryptUtils.encryptMD5ToString(macAddress).toLowerCase(Locale.ROOT)
        val ua = System.getProperty("http.agent") ?: ""
        val model = DeviceUtils.getModel()
        val androidID = DeviceUtils.getAndroidID()

        // 激活事件参数
        val jsonObject = JSONObject()
        jsonObject.put("imei", "")
        jsonObject.put("mac", macAddress)
        jsonObject.put("ua", ua)
        jsonObject.put("model", model)
        jsonObject.put("oaid", oaid)
        jsonObject.put("channel", channel)
        jsonObject.put("platform", "android")
        jsonObject.put("android_id", androidID)
        return jsonObject
    }

    // 获取当前用户的 ip
    private fun getUserIp(): String {
        if (ThreadUtils.isMainThread()) {
            throw UnsupportedOperationException("u can't use in MainThread")
        }

        val path = "https://whois.pconline.com.cn/ipJson.jsp?json=true"

        val okHttpRequest = Request.Builder()
            .url(path)
            .get()
            .build()

        val string = okHttpClient.newCall(okHttpRequest).execute().body?.string() ?: ""
        return runCatching {
            JSONObject(string).getString("ip")
        }.getOrElse { "" }
    }

}

