package com.gamexigua.watermelon.core.common.provider

import android.app.Activity
import androidx.annotation.Keep
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.REMOTE_CONTROL_SERVICE_CONTROL
import com.gamexigua.watermelon.core.common.service.IControlService

@Keep
object ControlServiceProvider {

    @Autowired(name = REMOTE_CONTROL_SERVICE_CONTROL)
    lateinit var controlService: IControlService

    init {
        ARouter.getInstance().inject(this)
    }

    fun toKaoPuYun(activity: Activity) {
        controlService.toKaoPuYun(activity)
    }

    fun toHiamyun() {
        controlService.toHaimayun()
    }
}