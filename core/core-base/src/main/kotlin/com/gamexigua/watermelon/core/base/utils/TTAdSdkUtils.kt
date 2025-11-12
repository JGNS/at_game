package com.gamexigua.watermelon.core.base.utils

import android.content.Context
import com.blankj.utilcode.util.AppUtils
import com.bytedance.sdk.openadsdk.TTAdConfig
import com.bytedance.sdk.openadsdk.TTAdConstant
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.gamexigua.watermelon.core.base.iml.TTPrivacyStatusController
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.base.BuildConfig
import com.orhanobut.logger.Logger

object TTAdSdkUtils {

    fun start(context: Context) {
        val appName = AppUtils.getAppName()
        val config = TTAdConfig.Builder()
            .appId(TTAdSdkConfig.APP_ID)
//            .useTextureView(true)
            .appName(appName)
            .allowShowNotify(true) //是否允许sdk展示通知栏提示,若设置为false则会导致通知栏不显示下载进度，存在违规风险，请勿随意更改
            .debug(BuildConfig.DEBUG)
            .directDownloadNetworkType(TTAdConstant.NETWORK_STATE_WIFI) //允许直接下载的网络状态集合,没有设置的网络下点击下载apk会有二次确认弹窗，弹窗中会披露应用信息
            .customController(TTPrivacyStatusController())
            .supportMultiProcess(false) //是否支持多进程，true支持
            .build()

        TTAdSdk.init(context, config)

        TTAdSdk.start(object : TTAdSdk.Callback {
            override fun success() {
                Logger.i("TTAdSdk.Callback success")
            }

            override fun fail(code: Int, msg: String?) {
                Logger.i("TTAdSdk.Callback fail code: $code _ msg: $msg")
            }
        })
    }
}