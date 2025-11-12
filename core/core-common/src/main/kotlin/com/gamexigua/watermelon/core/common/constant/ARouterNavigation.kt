package com.gamexigua.watermelon.core.common.constant

import android.app.Activity
import com.alibaba.android.arouter.launcher.ARouter

object ARouterNavigation {

    fun toKaopuyun(activity: Activity) {
        ARouter.getInstance()
            .build(ACTIVITY_URL_CONTROL_KAOPUYUN)
            .navigation(activity, MobileirdcAppCode.REQUEST_KPY)
    }

    // 前往海马云
    fun toHmcp(activity: Activity) {
        ARouter.getInstance()
            .build(ACTIVITY_URL_CONTROL_HAIMAYUN)
            .navigation(activity, MobileirdcAppCode.REQUEST_KPY)
    }

    // 前往安通
    fun toAnTong(activity: Activity) {
        ARouter.getInstance()
            .build(ACTIVITY_URL_CONTROL_ANTONG)
            .navigation(activity, MobileirdcAppCode.REQUEST_KPY)
    }

    fun toSearch() {
        ARouter.getInstance()
            .build(MAIN_ACTIVITY_SEARCH)
            .navigation()
    }
}