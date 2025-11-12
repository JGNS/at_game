package com.gamexigua.watermelon.core.common.service

import com.alibaba.android.arouter.facade.template.IProvider

/**
 * @desc 调度信息
 */
interface IDispatchService : IProvider {

    fun exitDispatch()

    fun exitDispatch(reason: String)

    fun onRequestDeviceSuccess()

    fun retryDispatch()

    fun reconnectDispatch()

}