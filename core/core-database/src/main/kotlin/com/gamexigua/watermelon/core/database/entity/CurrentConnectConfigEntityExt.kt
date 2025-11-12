package com.gamexigua.watermelon.core.database.entity

import com.gamexigua.watermelon.core.common.dispatch.DispatchBusiness
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.model.config.ServerListBean
import com.gamexigua.watermelon.core.model.dispatch.CloudGameReconnectState

fun CurrentConnectConfigEntity.insertCloudGameReconnectInfo(
    cloudGameReconnectState: CloudGameReconnectState,
    serverListBean: ServerListBean
) {

    val configId = cloudGameReconnectState.configId
    val cloudGameId = cloudGameReconnectState.gameId
    val roomId = cloudGameReconnectState.roomId

    isReconnect = true
    serverConfigId = configId
    serverRoomId = roomId

    irdcWSAddress = serverListBean.wsAddress
    irdcWSAddressBackup = serverListBean.wsBakAddress

    webrtcAddress = serverListBean.webrtcAddress
    webrtcAddressBackup = serverListBean.webrtcBakAddress

    val cloudGame = cloudGameReconnectState.isCloudGame

    if (cloudGame == 0) {
        business = DispatchBusiness.CLOUD_PC
    } else {
        gameId = cloudGameId
        business = DispatchBusiness.CLOUD_GAME

        platformType = if (serverListBean.tecentSwitch == 1) {
            PlatformType.TENCENT_CLOUD_GAME
        } else if (serverListBean.easyPlayerGameSwitch == 1) {
            PlatformType.EASY_PLAYER_CLOUD_GAME
        } else if (serverListBean.kaoPuYunSwitch == 1) {
            PlatformType.KAO_PU_PLAYER_CLOUD_GAME
        } else {
            PlatformType.BUKA_CLOUD_GAME
        }
    }
}