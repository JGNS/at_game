package com.gamexigua.open

import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.base.BaseApplication
import com.gamexigua.watermelon.core.base.utils.ProcessUtils
import com.tencent.vasdolly.helper.ChannelReaderUtil
import dagger.hilt.android.HiltAndroidApp


@HiltAndroidApp
class LePlayApp : BaseApplication() {

    override fun onCreate() {
        super.onCreate()
        if (ProcessUtils.isMainProcess(this)) {
            if (BuildConfig.DEBUG) {
                // 开启打印日志
                ARouter.openLog()
                // 开启调试模式(如果在InstantRun模式下运行，必须开启调试模式！线上版本需要关闭,否则有安全风险)
                ARouter.openDebug()
            }
            ARouter.init(this)
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        ARouter.getInstance().destroy()
    }

    /**
     * 获取 vasdolly 渠道号
     */
    override fun getChannel(): String? {
        return ChannelReaderUtil.getChannel(this)
    }
}
