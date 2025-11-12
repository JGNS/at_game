package com.gamexigua.watermelon.core.data.service

import android.content.Context
import com.alibaba.android.arouter.facade.annotation.Route
import com.gamexigua.watermelon.core.common.constant.CORE_DATA_SERVICE_SERVER_ROOM
import com.gamexigua.watermelon.core.common.service.IServerRoomService
import com.gamexigua.watermelon.core.data.websocket.irdc.ServerRoomManage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@Route(path = CORE_DATA_SERVICE_SERVER_ROOM)
class ServerRoomService : IServerRoomService {

    lateinit var serverRoomManage: ServerRoomManage

    override fun init(context: Context?) {
        val appContext = context?.applicationContext ?: throw IllegalStateException()
        val hiltEntryPoint = EntryPointAccessors.fromApplication(appContext, ServerRoomServiceEntryPoint::class.java)
        this.serverRoomManage = hiltEntryPoint.serverRoomManage()
    }

    override fun logout() {
        serverRoomManage.logout()
    }

    override fun close() {
        serverRoomManage.closeWebSocket()
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ServerRoomServiceEntryPoint {
    fun serverRoomManage(): ServerRoomManage
}