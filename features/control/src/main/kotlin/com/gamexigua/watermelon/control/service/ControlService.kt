package com.gamexigua.watermelon.control.service

import android.app.Activity
import android.content.Context
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_URL_CONTROL_HAIMAYUN
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_URL_CONTROL_KAOPUYUN
import com.gamexigua.watermelon.core.common.constant.REMOTE_CONTROL_SERVICE_CONTROL
import com.gamexigua.watermelon.core.common.service.IControlService

@Route(path = REMOTE_CONTROL_SERVICE_CONTROL)
class ControlService : IControlService {
    override fun init(context: Context?) {
    }

    override fun toKaoPuYun(activity: Activity) {
        ARouter.getInstance()
            .build(ACTIVITY_URL_CONTROL_KAOPUYUN)
            .navigation(activity, 123456)
    }

    override fun toHaimayun() {
        ARouter.getInstance()
            .build(ACTIVITY_URL_CONTROL_HAIMAYUN)
            .navigation()
    }
}