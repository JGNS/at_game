package com.gamexigua.watermelon.core.data.websocket.irdc

import android.os.Build
import com.blankj.utilcode.util.DeviceUtils
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.event.ConnectFailedEvent
import com.gamexigua.watermelon.core.base.event.ConnectSuccessEvent
import com.gamexigua.watermelon.core.base.event.KpyIrdcEvent
import com.gamexigua.watermelon.core.base.mobileirdc.manage.MobileirdcWebSocketData
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_CREATE_SESSION_ERROR
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_CREATE_SESSION_TIMEOUT_LOGOUT
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_GET_THIRD_PARTY_TOKEN_ERROR
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_LOGIN_ERROR
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.websocket.dispatch.REASON_UN_EXPECT
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.database.entity.CurrentConnectConfigEntity
import com.gamexigua.watermelon.core.database.entity.KaoPuCloudExtra
import com.neovisionaries.ws.client.WebSocket
import com.neovisionaries.ws.client.WebSocketAdapter
import com.neovisionaries.ws.client.WebSocketFactory
import com.neovisionaries.ws.client.WebSocketFrame
import com.neovisionaries.ws.client.WebSocketState
import com.orhanobut.logger.Logger
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

// 登录异常
const val CODE_LOGOUT = 457
const val CODE_CLOSE = 456

const val REASON_LOGOUT = "logout"
const val REASON_CLOSE = "close"

class ServerRoomManage(
    private val tokenManager: TokenManager,
    private val userManager: UserManager,
    private val configDao: CurrentConnectConfigDao
) {

    private val TAG = "ServerRoomManage"
    private var serverRoomWebSocket: WebSocket? = null
    private lateinit var connectConfig: CurrentConnectConfigEntity
    private var heartBeatThreadPool: ScheduledExecutorService? = null

    // 用户判断logout的类型，因为logout的原因有很多种
    private var logoutReason = ""

    fun connectIRDC() {
        connectConfig = configDao.getCurrentConnectConfig()

        val irdcWSAddress = connectConfig.irdcWSAddress

        if (irdcWSAddress.isNotEmpty()) {
            val uri = "ws://$irdcWSAddress/ws"
            Logger.i("$TAG connectIRDC: $uri")
            serverRoomWebSocket = WebSocketFactory()
                .createSocket(uri, 5000)
                .addListener(webSocketAdapter)
                .connectAsynchronously()
        } else {
            throw IllegalArgumentException("irdcWSAddress is null or empty")
        }
    }

    private val webSocketAdapter = object : WebSocketAdapter() {

        override fun onStateChanged(websocket: WebSocket?, newState: WebSocketState?) {
            Logger.i("$TAG onStateChanged: $newState")
            if (newState == WebSocketState.CLOSED) {
                // 属于连接异常断开
                closedByUser(CODE_CLOSE, REASON_CLOSE)
            }
        }

        override fun onConnected(websocket: WebSocket?, headers: MutableMap<String, MutableList<String>>?) {
            sendHandshakeMessage()
        }

        override fun onTextMessage(websocket: WebSocket?, text: String?) {
            Logger.i("${TAG} onTextMessage : $text")
            if (!text.isNullOrEmpty()) {
                runCatching {
                    val jsonObject = JSONObject(text)
                    val cmd = jsonObject.getString(MobileirdcWebSocketData.CMD)
                    when (cmd) {
                        MobileirdcWebSocketData.HANDSHAKE -> {
                            parseHandShakeData(jsonObject)
                        }

                        MobileirdcWebSocketData.LOGIN -> {
                            parseLoginData(jsonObject)
                        }

                        MobileirdcWebSocketData.GET_THIRD_PARTY_TOKEN -> {
                            parseThirdPartyToken(jsonObject)
                        }

                        MobileirdcWebSocketData.CREATE_SESSION -> {
                            parseCreateSessionData(jsonObject)
                        }

                        MobileirdcWebSocketData.UNEXPECT -> {
                            closeWebSocket(REASON_UN_EXPECT)
                        }

                        MobileirdcWebSocketData.CHANGE_BITRATE, MobileirdcWebSocketData.HANGUP -> {
                            parseEventInfo(cmd, jsonObject)
                        }

                        MobileirdcWebSocketData.LOGOUT -> {
                            if (logoutReason.isNotEmpty()) {
                                closeWebSocket(CODE_LOGOUT, logoutReason)
                            } else {
                                closeWebSocket(CODE_LOGOUT, REASON_LOGOUT)
                            }
                        }

                        else -> {

                        }
                    }
                }
            }
        }

        override fun onDisconnected(
            websocket: WebSocket?,
            serverCloseFrame: WebSocketFrame?,
            clientCloseFrame: WebSocketFrame?,
            closedByServer: Boolean
        ) {
            stopSendHeartBeatMessage()

            /**
             * 断开连接的错误码
             * closeCode: 1000 closeReason: logout
             */
            val closeCode = clientCloseFrame?.closeCode ?: -1
            val closeReason = clientCloseFrame?.closeReason ?: ""

            Logger.i("$TAG onDisconnected closedByServer: $closedByServer closeCode: $closeCode closeReason: $closeReason")

            if (!closedByServer) {
                closedByUser(closeCode, closeReason)
            }
        }
    }

    /**
     * 发送握手包
     */
    private fun sendHandshakeMessage() {
        val isClodPc = false
        val gameId = connectConfig.gameId
        val manufacturer = DeviceUtils.getManufacturer()
        val model = DeviceUtils.getModel()

        val modelName = "$manufacturer $model"
        val userId = userManager.getUserInfo()!!.userId?:""
        val cpuName = Build.HARDWARE

        val handshakeMessage = MobileirdcWebSocketData
            .getHandshakeMessage(isClodPc, gameId, modelName = modelName, sn = userId, cpuName = cpuName)
        sendMessage(handshakeMessage)
    }

    fun sendMessage(message: String) {
        val socketState = serverRoomWebSocket?.state
        if (socketState == WebSocketState.OPEN) {
            Logger.i("$TAG sendMessage: $message")
            if (message.isNotEmpty()) {
                serverRoomWebSocket?.sendText(message)
            }
        } else {
            Logger.i("$TAG sendMessage error: $message")
        }
    }

    private fun parseHandShakeData(jsonObject: JSONObject) {
        val token = tokenManager.getToken()!!
        val userId = userManager.getUserInfo()!!.userId?:""
        val loginMessage = MobileirdcWebSocketData.getLoginMessage(token, userId)
        sendMessage(loginMessage)
    }

    private fun parseLoginData(jsonObject: JSONObject) {
        val loginBody = jsonObject.getJSONObject(MobileirdcWebSocketData.BODY)
        if (loginBody.getInt("code") == 0) {
            loginSuccess()
            // 开始发心跳
            sendHeartBeatMessage()
        } else {
            // login error
            closeWebSocket(CODE_CLOSE, REASON_LOGIN_ERROR)
        }
    }

    private fun loginSuccess() {
        // 获取当前的 platformType
        val platformType = connectConfig.platformType
        Logger.i("platformType: $platformType")
        if (platformType == PlatformType.KAO_PU_PLAYER_CLOUD_GAME) {
            sendMessage(MobileirdcWebSocketData.getThirdPartyToken())
        }
    }

    private fun parseThirdPartyToken(jsonObject: JSONObject) {
        val parseThirdPartyTokenBody = jsonObject.getJSONObject(MobileirdcWebSocketData.BODY)
        if (parseThirdPartyTokenBody.getInt("code") == 0) {
            val platformType = connectConfig.platformType
            if (platformType == PlatformType.KAO_PU_PLAYER_CLOUD_GAME) {
                val kaoPuCloudExtra = KaoPuCloudExtra()
                kaoPuCloudExtra.KaoPuToken = parseThirdPartyTokenBody.getString("token")
                connectConfig.KaoPuGameExtra = kaoPuCloudExtra
                configDao.insertCurrentConnectConfig(connectConfig)
                sendMessage(MobileirdcWebSocketData.getCreateSessionMessage())
            }
        } else {
            closeWebSocket(CODE_CLOSE, REASON_GET_THIRD_PARTY_TOKEN_ERROR)
        }
    }

    private fun parseCreateSessionData(jsonObject: JSONObject) {
        val createSessionBody = jsonObject.getJSONObject(MobileirdcWebSocketData.BODY)
        if (createSessionBody.getInt("code") == 0) {
            val platformType = connectConfig.platformType
            if (platformType == PlatformType.KAO_PU_PLAYER_CLOUD_GAME) {
                val hostname = createSessionBody.getString("hostname")
                val kaoPuGameServerSession = createSessionBody.getString("server_session")
                val isUseBefore = createSessionBody.getBoolean("is_use_before")

                connectConfig.deviceHostName = hostname
                connectConfig.isReconnect = isUseBefore

                val kaoPuGameExtra = connectConfig.KaoPuGameExtra
                if (kaoPuGameExtra != null) {
                    kaoPuGameExtra.kaoPuSession = kaoPuGameServerSession
                    configDao.insertCurrentConnectConfig(connectConfig)
                    // 连接完成，进入远程页面
                    EventBus.getDefault().post(ConnectSuccessEvent(platformType))
                } else {
                    // token 没有获取到，连接了也是白搭，所以重新去获取token
                    sendMessage(MobileirdcWebSocketData.getThirdPartyToken())
                }
            }
        } else if (createSessionBody.getInt("code") == 14) {
            logout(REASON_CREATE_SESSION_TIMEOUT_LOGOUT)
        } else {
            logout(REASON_CREATE_SESSION_ERROR)
        }
    }

    fun closeWebSocket(reason: String = REASON_CLOSE) {
        closeWebSocket(CODE_CLOSE, reason)
    }

    fun logout(reason: String = MobileirdcWebSocketData.LOGOUT) {
        logoutReason = reason
        sendMessage(MobileirdcWebSocketData.getLogoutEvent())
    }

    /**
     * 关闭 webSocket
     */
    private fun closeWebSocket(code: Int, reason: String) {
        Logger.e("$TAG closeWebSocket: $code $reason")
        val socketState = serverRoomWebSocket?.state
        if (socketState == WebSocketState.OPEN) {
            serverRoomWebSocket?.disconnect(code, reason)
        } else {
            Logger.i("$TAG closeWebSocket failed, webSocketState: $socketState")
        }
    }

    private fun closedByUser(closeCode: Int, closeReason: String) {
        if (CODE_CLOSE == closeCode || CODE_LOGOUT == closeCode) {
            when (closeReason) {
                REASON_CREATE_SESSION_TIMEOUT_LOGOUT -> {
                    Toaster.show("机器超时已经被释放, 请重新连接")
                    EventBus.getDefault().post(ConnectFailedEvent(closeReason))
                }

                REASON_LOGIN_ERROR -> {
                    EventBus.getDefault().post(ConnectFailedEvent(closeReason))
                }

                REASON_UN_EXPECT -> {
                    EventBus.getDefault().post(ConnectFailedEvent(closeReason))
                }

                REASON_CLOSE -> {
                    EventBus.getDefault().post(ConnectFailedEvent(closeReason))
                }
            }

        } else {
            // 未知的关闭，也需要关闭loading弹窗和排队弹窗
            // 需要判断当前是否在远程页面
        }
    }

    private fun sendHeartBeatMessage() {
        stopSendHeartBeatMessage()
        heartBeatThreadPool = Executors.newScheduledThreadPool(1).also {
            it.scheduleAtFixedRate({
                // 发送心跳命令
                sendMessage(MobileirdcWebSocketData.getHeartBeatMessage())
            }, 0, 10, TimeUnit.SECONDS)
        }
    }

    private fun stopSendHeartBeatMessage() {
        heartBeatThreadPool?.shutdown()
        heartBeatThreadPool = null
    }

    private fun parseEventInfo(cmd: String, jsonObject: JSONObject) {
        val eventInfoBody = jsonObject[MobileirdcWebSocketData.BODY] as JSONObject
        if (eventInfoBody.getInt(MobileirdcWebSocketData.CODE) == 0) {
            val kpyIrdcEvent = KpyIrdcEvent(cmd, jsonObject.getJSONObject("body").toString())
            EventBus.getDefault().post(kpyIrdcEvent)
        }
    }
}