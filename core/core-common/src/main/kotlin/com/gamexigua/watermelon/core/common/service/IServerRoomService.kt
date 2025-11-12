package com.gamexigua.watermelon.core.common.service

import com.alibaba.android.arouter.facade.template.IProvider

/**
 * @desc 机房连接
 */
interface IServerRoomService : IProvider {

    fun logout()

    fun close()

}