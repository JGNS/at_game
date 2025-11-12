package com.gamexigua.watermelon.core.data.repository.control

import com.blankj.utilcode.util.PathUtils
import com.gamexigua.watermelon.core.base.mobileirdc.manage.MobileirdcWebSocketData
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.websocket.irdc.ServerRoomManage
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.toRequestBody
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.File
import java.lang.StringBuilder
import javax.inject.Inject

class KaoPuYunRepositoryIml @Inject constructor(
    private val currentConnectConfigDao: CurrentConnectConfigDao,
    private val serverRoomManage: ServerRoomManage,
    private val client: LePlayClient,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : KaoPuYunRepository {

    override fun getKaoPuChannelID(): String {
        return currentConnectConfigDao.getCurrentConnectConfig().KaoPuGameExtra?.KaoPuToken ?: ""
    }

    override fun getKaoPuToken(): String {
        return currentConnectConfigDao.getCurrentConnectConfig().KaoPuGameExtra?.KaoPuToken ?: ""
    }

    override fun isReconnect(): Boolean {
        return currentConnectConfigDao.getCurrentConnectConfig().isReconnect
    }

    override fun getKaoPuSession(): String {
        return currentConnectConfigDao.getCurrentConnectConfig().KaoPuGameExtra?.kaoPuSession ?: ""
    }

    override fun getCurrentGameId(): Int {
        return currentConnectConfigDao.getCurrentConnectConfig().gameId
    }

    override fun changeResolutionOrFps(level: Int) {
        val bitrateEventByKaoPu = MobileirdcWebSocketData.getChangeBitrateEventByKaoPu(level)
        serverRoomManage.sendMessage(bitrateEventByKaoPu)
    }

    override fun getKaoPuYunChannelID(onError: (String) -> Unit): Flow<String> {
        return flow {
            val serverRoomId = currentConnectConfigDao.getCurrentConnectConfig().serverRoomId

            val machJsonConfig = JSONObject().apply {
                put("dev_type", "android")
                put("type", 1)
                put("platform", "android")
            }

            if (serverRoomId != 0) {
                machJsonConfig.put("roomId", serverRoomId)
            }

            val requestBody = machJsonConfig.toRequestBody("application/json".toMediaTypeOrNull())

            client.getMachineList(requestBody).suspendOnSuccess {
                if (data.code == 0) {
                    val kaoPuYunChannelId = data.data?.firstOrNull()?.roomList?.firstOrNull()?.kaoPuYunChannelId
                    if (!kaoPuYunChannelId.isNullOrEmpty()) {
                        emit(kaoPuYunChannelId)
                        return@suspendOnSuccess
                    }
                }
                onError("not fond kaoPuYun channelId")
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    /**
     * 获取自定义键盘的路径
     */
    override fun getCustomKeyboardPath(): String {
        // 获取用户id
        val userId = UserManager.getUserInfo()?.userId ?: "not_fond"

        // 获取游戏id
        val gameId = currentConnectConfigDao.getCurrentConnectConfig().gameId

        //  编辑键盘. 先判断当前游戏下, 是否已经有设置键盘.
        val basePath = PathUtils.getExternalAppFilesPath()
        val separator = File.separator

        val stringBuilder = StringBuilder()
        return stringBuilder.append(basePath)
            .append(separator)
            .append("customKeyboard")
            .append(separator)
            .append(userId)
            .append(separator)
            .append("${gameId}.cfg")
            .toString()
    }

    override fun leaveTemporarily(duration: Int) {
        val hangupMessage = MobileirdcWebSocketData.getHangupMessage(duration.toLong())
        serverRoomManage.sendMessage(hangupMessage)
    }
}