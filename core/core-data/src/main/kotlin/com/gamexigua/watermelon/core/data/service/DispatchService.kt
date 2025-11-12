package com.gamexigua.watermelon.core.data.service

import android.content.Context
import com.alibaba.android.arouter.facade.annotation.Route
import com.gamexigua.watermelon.core.common.constant.CORE_DATA_SERVICE_DISPATCH
import com.gamexigua.watermelon.core.common.service.IDispatchService
import com.gamexigua.watermelon.core.data.websocket.dispatch.DisPatchCenterManage
import com.gamexigua.watermelon.core.data.websocket.dispatch.REASON_HMCP_REQUEST_DEV_SUCCESS
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@Route(path = CORE_DATA_SERVICE_DISPATCH)
class DispatchService : IDispatchService {

    lateinit var disPatchCenterManage: DisPatchCenterManage

    override fun init(context: Context?) {
        val appContext = context?.applicationContext ?: throw IllegalStateException()
        val hiltEntryPoint = EntryPointAccessors.fromApplication(appContext, DispatchServiceEntryPoint::class.java)
        this.disPatchCenterManage = hiltEntryPoint.disPatchCenterManage()
    }

    override fun exitDispatch() {
        disPatchCenterManage.exitDispatch()
    }

    override fun exitDispatch(reason: String) {
        disPatchCenterManage.exitDispatch(reason)
    }

    override fun onRequestDeviceSuccess() {
        disPatchCenterManage.exitDispatch(REASON_HMCP_REQUEST_DEV_SUCCESS)
    }

    override fun retryDispatch() {
        disPatchCenterManage.retryDispatch()
    }

    override fun reconnectDispatch() {
        disPatchCenterManage.connectDispatch()
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DispatchServiceEntryPoint {
    fun disPatchCenterManage(): DisPatchCenterManage
}