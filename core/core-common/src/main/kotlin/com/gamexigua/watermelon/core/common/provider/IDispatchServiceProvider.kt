package com.gamexigua.watermelon.core.common.provider

import androidx.annotation.Keep
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.CORE_DATA_SERVICE_DISPATCH
import com.gamexigua.watermelon.core.common.service.IDispatchService

@Keep
object IDispatchServiceProvider {

    @Autowired(name = CORE_DATA_SERVICE_DISPATCH)
    lateinit var dispatchService: IDispatchService

    init {
        ARouter.getInstance().inject(this)
    }

    /**
     * 在调度机房中退出, 也就是logou
     */
    fun exitDispatch() {
        dispatchService.exitDispatch()
    }

    /**
     * 在调度机房中退出, 也就是logou
     */
    fun exitDispatch(reason: String) {
        dispatchService.exitDispatch(reason)
    }

    fun onRequestDeviceSuccess() {
        dispatchService.onRequestDeviceSuccess()
    }

    fun retryDispatch() {
        dispatchService.retryDispatch()
    }

    fun reconnectDispatch() {
        dispatchService.reconnectDispatch()
    }
}