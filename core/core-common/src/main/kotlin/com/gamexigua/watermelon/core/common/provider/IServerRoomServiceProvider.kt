package com.gamexigua.watermelon.core.common.provider

import androidx.annotation.Keep
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.CORE_DATA_SERVICE_SERVER_ROOM
import com.gamexigua.watermelon.core.common.service.IServerRoomService

/**
 * @desc 机房连接
 */
@Keep
object IServerRoomServiceProvider {

    @Autowired(name = CORE_DATA_SERVICE_SERVER_ROOM)
    lateinit var serverRoomService: IServerRoomService

    init {
        ARouter.getInstance().inject(this)
    }

    /**
     * 下机结算.logout
     */
    fun logout() {
        serverRoomService.logout()
    }

    fun close() {
        serverRoomService.close()
    }
}