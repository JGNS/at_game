package com.gamexigua.watermelon.core.data.websocket.dispatch

import android.os.Build
import com.blankj.utilcode.util.DeviceUtils
import com.bukayun.netconnectclient.UDPNetworkQuality
import com.gamexigua.watermelon.core.base.event.ConnectFailedEvent
import com.gamexigua.watermelon.core.base.event.QueueDialogEvent
import com.gamexigua.watermelon.core.base.event.QueueDialogEventType
import com.gamexigua.watermelon.core.base.event.SupplierEvent
import com.gamexigua.watermelon.core.base.mobileirdc.manage.MobileirdcWebSocketData
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_EMPTY_DC_LIST
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_RUN_OUT_OF_TIME
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.common.dispatch.DispatchBusiness
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.websocket.irdc.CODE_CLOSE
import com.gamexigua.watermelon.core.data.websocket.irdc.REASON_CLOSE
import com.gamexigua.watermelon.core.data.websocket.irdc.ServerRoomManage
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.database.entity.CurrentConnectConfigEntity
import com.gamexigua.watermelon.core.database.entity.asEntity
import com.gamexigua.watermelon.core.model.dispatch.DispatchDevSuccessInfo
import com.gamexigua.watermelon.core.model.dispatch.DispatchMachineInfo
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo
import com.neovisionaries.ws.client.WebSocket
import com.neovisionaries.ws.client.WebSocketAdapter
import com.neovisionaries.ws.client.WebSocketException
import com.neovisionaries.ws.client.WebSocketFactory
import com.neovisionaries.ws.client.WebSocketFrame
import com.neovisionaries.ws.client.WebSocketState
import com.orhanobut.logger.Logger
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.greenrobot.eventbus.EventBus
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

const val CODE_GOODBYE = 3121

const val REASON_GOODBYE_AFTER_CONNECT_IRDC = "goodbye_after_connect_irdc"
const val REASON_GOODBYE_CLOSE_WS = "goodbye_close_ws"

const val REASON_GOODBYE_RETRY_CONNECT = "goodbye_retry_connect"

// 连接 WebSocket 超时
const val REASON_ON_CONNECT_ERROR = "on_connect_error"

// 退出排队
const val REASON_EXIT_QUEUE = "exit_queue"

// 海马云机器获取成功过
const val REASON_HMCP_REQUEST_DEV_SUCCESS = "hmcp_request_dev_success"

// 信令异常
const val REASON_UN_EXPECT = "un_expect"

const val REASON_DISPATCH_CENTER_CONNECT_ERROR = "dispatch_center_connect_error"

class DisPatchCenterManage(
    private val tokenManager: TokenManager,
    private val configDao: CurrentConnectConfigDao,
    private val serverRoomManage: ServerRoomManage
) {

    private val TAG = "DisPatchCenterManage"
    private var disPatchCenterWebSocket: WebSocket? = null
    private lateinit var connectConfig: CurrentConnectConfigEntity
    private var heartBeatThreadPool: ScheduledExecutorService? = null

    /**
     * 用户判断logout的类型，因为logout的原因有很多种
     */
    private var goodByeReason = MobileirdcWebSocketData.GOODBYE

    fun connectDispatch() {
        connectConfig = configDao.getCurrentConnectConfig()
        val dispatchEntity = connectConfig.dispatchEntity
        if (dispatchEntity != null) {
            val dispatchAddress = dispatchEntity.dispatchAddress
            val websocketUrl = "ws://$dispatchAddress/signal"
            Logger.i("createSocket websocketUrl: $websocketUrl")
            disPatchCenterWebSocket = WebSocketFactory()
                .createSocket(websocketUrl, 5000)
                .addListener(webSocketAdapter)
                .connectAsynchronously()
        } else {
            throw NullPointerException("dispatchEntity is null")
        }
    }

    private val webSocketAdapter = object : WebSocketAdapter() {

        override fun onStateChanged(websocket: WebSocket?, newState: WebSocketState?) {
            Logger.w("$TAG onStateChanged: $newState")
        }

        override fun onConnected(
            websocket: WebSocket?,
            headers: MutableMap<String, MutableList<String>>?
        ) {
            Logger.d("$TAG onConnected")
            sendHandshakeMessage()
        }

        override fun onConnectError(websocket: WebSocket?, exception: WebSocketException?) {
            super.onConnectError(websocket, exception)
            EventBus.getDefault().post(ConnectFailedEvent(REASON_ON_CONNECT_ERROR))
            Logger.w("$TAG onConnectError: ${exception?.message}")
        }

        override fun onDisconnected(
            websocket: WebSocket?,
            serverCloseFrame: WebSocketFrame?,
            clientCloseFrame: WebSocketFrame?,
            closedByServer: Boolean
        ) {
            // 断开连接的错误码
            val closeCode = clientCloseFrame?.closeCode ?: -1
            val closeReason = clientCloseFrame?.closeReason ?: ""

            stopSendHeartBeatMessage()

            Logger.w("$TAG onDisconnected closeCode: $closeCode closeReason: $closeReason closedByServer: $closedByServer")

            if (!closedByServer) {
                closedByUser(closeCode, goodByeReason)
            }
        }

        override fun onTextMessage(websocket: WebSocket?, text: String?) {
            Logger.i("onTextMessage : $text")
            if (!text.isNullOrEmpty()) {
                runCatching {
                    val jsonObject = JSONObject(text)
                    val cmd = jsonObject.getString(MobileirdcWebSocketData.CMD)
                    when (cmd) {
                        MobileirdcWebSocketData.HANDSHAKE -> {
                            parseHandShakeData(jsonObject)
                        }

                        MobileirdcWebSocketData.CHECK_DC_LIST -> {
                            parseCheckDCList(jsonObject)
                        }

                        MobileirdcWebSocketData.DEV_SUCCESS -> {
                            parseDevSuccess(jsonObject)
                        }

                        MobileirdcWebSocketData.GOODBYE -> {
                            closeWebSocket(reason = goodByeReason)
                        }

                        MobileirdcWebSocketData.ON_QUEUE -> {
                            // 排队
                            onQueue(jsonObject)
                        }

                        MobileirdcWebSocketData.UNEXPECT -> {
                            goodByte(REASON_UN_EXPECT)
                        }

                        MobileirdcWebSocketData.RUN_OUT_OF_TIME -> {
                            closeWebSocket(reason = REASON_RUN_OUT_OF_TIME)
                        }
                    }
                }
            }
        }
    }

    private fun sendHandshakeMessage() {
        val token = tokenManager.getToken() ?: ""
        val userId = UserManager.getUserInfo()?.userId?:""
        val business = connectConfig.business

        val manufacturer = DeviceUtils.getManufacturer()
        val model = DeviceUtils.getModel()

        val modelName = "$manufacturer $model"
        val cpuName = Build.HARDWARE

        val handshakeMessage = MobileirdcWebSocketData.getHandshakeMessageByDispatch(
            token, userId,
            business = business,
            modelName = modelName,
            sn = userId,
            cpuName = cpuName
        )

        Logger.i("handshakeMessage: $handshakeMessage")

        sendMessage(handshakeMessage)
    }

    fun sendMessage(message: String) {
        val socketState = disPatchCenterWebSocket?.state
        if (socketState == WebSocketState.OPEN) {
            Logger.i("$TAG sendMessage: $message")
            if (message.isNotEmpty()) {
                disPatchCenterWebSocket?.sendText(message)
            }
        } else {
            Logger.i("$TAG socketState error: $message")
        }
    }

    private fun parseHandShakeData(jsonObject: JSONObject) {
        val handShakeCode =
            jsonObject.getJSONObject(MobileirdcWebSocketData.BODY)
                .getInt(MobileirdcWebSocketData.CODE)
        if (handShakeCode == 0) {
            sendHeartBeatMessage()
            checkDCList()
        }
    }

    private fun sendHeartBeatMessage() {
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

    /**
     * 获取dc信息
     */
    private fun checkDCList() {
        val business = connectConfig.business
        if (business == DispatchBusiness.CLOUD_PC) {
            throw NotImplementedError("暂时不支持云电脑")
        } else if (business == DispatchBusiness.CLOUD_GAME) {
            val checkDcListMessage =
                MobileirdcWebSocketData.getCheckDcList(gameId = connectConfig.gameId)
            sendMessage(checkDcListMessage)
        }
    }

    private fun parseCheckDCList(jsonObject: JSONObject) {
        val dispatchListArray = jsonObject.getJSONObject(MobileirdcWebSocketData.BODY)
        val dcList = kotlin.runCatching {
            val moshi: Moshi = Moshi.Builder().build()
            val type = Types.newParameterizedType(List::class.java, DispatchMachineInfo::class.java)
            val adapter: JsonAdapter<List<DispatchMachineInfo>> = moshi.adapter(type)
            adapter.fromJson(dispatchListArray.getString("dc_list"))
        }.getOrElse { arrayListOf() }

        if (!dcList.isNullOrEmpty()) {
            val business = connectConfig.business
            if (business == DispatchBusiness.CLOUD_PC) {
                throw NotImplementedError("暂时不支持云电脑")
            } else if (business == DispatchBusiness.CLOUD_GAME) {
                // 修改成，默认全部走安通
                val target = AnTongSdk.TARGET
                val pingDispatchDataList = pingDispatchDataList(dcList, target)
                sendMessage(pingDispatchDataList.toString())
            }
        } else {
            // dc 列表为空，关闭 WebSocket
            closeWebSocket(CODE_GOODBYE, REASON_EMPTY_DC_LIST)
        }
    }

    private fun closeWebSocket(code: Int = CODE_CLOSE, reason: String = REASON_CLOSE) {
        Logger.e("$TAG closeWebSocket: $code $reason")
        goodByeReason = reason
        disPatchCenterWebSocket?.disconnect(code, reason)
    }

    private fun pingDispatchDataList(dispatchMachineInfoList: List<DispatchMachineInfo>, target: String): JSONObject {
        val pingList = JSONArray()
        for (dispatchMachineInfo in dispatchMachineInfoList) {
            val supplier = dispatchMachineInfo.supplier
            // 判断当前机房是否满足 target 设置的机房
            val isTargetMatch = target.isNotEmpty() && (
                    (supplier == HmcpSdk.SUPPLIER && target == HmcpSdk.TARGET) ||
                            (supplier == AnTongSdk.SUPPLIER && target == AnTongSdk.TARGET)
                    )

            // 如果机房满足，则直接设置66
            if (isTargetMatch) {
                pingList.put(getPingResult(dispatchMachineInfo.id, 66))
            } else {
                // 如果机房不满足，且 target 为空也设置
                if (target.isEmpty()) {
                    pingList.put(getPingResult(dispatchMachineInfo.id, 66))
                } else {
                    // target 不为空，说明当前机房不可用
                    pingList.put(getPingResult(dispatchMachineInfo.id, -1))
                }
            }


            /**
             * 2024年9月22日 水哥说测速可以放弃了

            // 说明是布卡云机房
            val isBukayun = dispatchMachineInfo.tecentSwitch != 1 &&
            dispatchMachineInfo.kaopuyunSwitch != 1 &&
            dispatchMachineInfo.easyplayerGameSwitch != 1

            // 说明是靠谱云机房
            val kaopuyunSwitch = dispatchMachineInfo.kaopuyunSwitch

            val appSpeedAddr = dispatchMachineInfo.appSpeedAddr
            val split = appSpeedAddr.split(":")
            val ip = split[0]
            val port = split[1].toInt()

            Logger.i("AppConstant.BKY_CLOSE: ${AppConstant.BKY_CLOSE}")
            Logger.i("isBukayun: ${isBukayun}")

            if (AppConstant.BKY_CLOSE && isBukayun) {
            pingList.put(getPingResult(dispatchMachineInfo.id, -1))
            } else {
            val speedTest = speedTest(ip, port)
            pingList.put(getPingResult(dispatchMachineInfo.id, speedTest))
            }
             **/
        }

        return getNiceDcList(pingList, JSONObject())
    }

    private fun getPingResult(id: Int, ping: Int): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("ping", ping)
        }
    }

    private fun speedTest(ip: String, port: Int): Int {
        val duration = 1000
        val count = 10
        val buffer = 640

        Logger.i("speedTest: $ip port: $port")

        return kotlin.runCatching {
            UDPNetworkQuality
                .getInstance()
                .startAsync(ip, port, duration, count, buffer)
                .delay
        }.getOrElse { -1 }
    }

    private fun getNiceDcList(dcListJson: JSONArray, easyPlayerList: JSONObject): JSONObject {
        val niceDcBodyJSONObject = JSONObject().apply {
            put("dc_list", dcListJson)
            put("easyplayer_list", easyPlayerList)
        }

        return JSONObject().apply {
            put("cmd", "nice_dc_list")
            put("cmd_id", 9999)
            put("body", niceDcBodyJSONObject)
        }
    }

    /**
     * 开始排队
     */
    private fun onQueue(jsonObject: JSONObject) {
        val dispatchQueueInfo = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
            .adapter(DispatchQueueInfo::class.java)
            .fromJson(jsonObject.getString("body"))

        if (dispatchQueueInfo != null) {
            // 当前是否是第一次进入排队队列
            val queueState = connectConfig.isQueue
            val gameId = connectConfig.gameId

            if (!queueState) {
                connectConfig.isQueue = true
                connectConfig.startQueueTime = System.currentTimeMillis() / 1000
                connectConfig.dispatchQueueEntity = dispatchQueueInfo.asEntity()
                configDao.insertCurrentConnectConfig(connectConfig)

                val dialogEvent = QueueDialogEvent(QueueDialogEventType.QUEUE_DIALOG_SHOW, dispatchQueueInfo, gameId)
                EventBus.getDefault().post(dialogEvent)
            } else {
                connectConfig.dispatchQueueEntity = dispatchQueueInfo.asEntity()
                configDao.insertCurrentConnectConfig(connectConfig)
                val dialogEvent = QueueDialogEvent(QueueDialogEventType.QUEUE_DIALOG_DATA_UPDATE, dispatchQueueInfo, gameId)
                EventBus.getDefault().post(dialogEvent)
            }
        }
    }

    /**
     * dev SUCCESS
     */
    private fun parseDevSuccess(devSuccessJSONObject: JSONObject) {
        val devSuccessBody = devSuccessJSONObject.getJSONObject(MobileirdcWebSocketData.BODY)
        val dispatchQueueInfo = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
            .adapter(DispatchDevSuccessInfo::class.java)
            .fromJson(devSuccessBody.toString())

        if (dispatchQueueInfo != null) {
            // 如果有排队的情况的话，先获取排队结束的时间
            if (connectConfig.isQueue) {
                connectConfig.finishQueueTime = System.currentTimeMillis() / 1000
            }

            connectConfig.deviceHostName = dispatchQueueInfo.hostname

            connectConfig.irdcWSAddress = dispatchQueueInfo.wsAddress
            connectConfig.irdcWSAddressBackup = dispatchQueueInfo.wsBakAddress

            connectConfig.webrtcAddress = dispatchQueueInfo.webrtcAddress
            connectConfig.webrtcAddressBackup = dispatchQueueInfo.webrtcBakAddress

            val business = connectConfig.business
            if (business == DispatchBusiness.CLOUD_GAME) {
                connectConfig.serverConfigId = dispatchQueueInfo.configId
                connectConfig.serverRoomId = dispatchQueueInfo.id
                when (dispatchQueueInfo.dcType) {
                    1 -> {
                        connectConfig.platformType = PlatformType.TENCENT_CLOUD_GAME
                    }

                    3 -> {
                        connectConfig.platformType = PlatformType.EASY_PLAYER_CLOUD_GAME
                    }

                    4 -> {
                        connectConfig.platformType = PlatformType.KAO_PU_PLAYER_CLOUD_GAME
                    }

                    2 -> {
                        // 海马云
                        connectConfig.platformType = PlatformType.HAI_MA_PLAYER_CLOUD_GAME
                    }

                    6 -> {
                        // 安通云
                        connectConfig.platformType = PlatformType.AN_TONG_PLAYER_CLOUD_GAME
                    }

                    else -> {
                        connectConfig.platformType = PlatformType.BUKA_CLOUD_GAME
                    }
                }
            }

            connectConfig.coturn = dispatchQueueInfo.coturn
            configDao.insertCurrentConnectConfig(connectConfig)

            // 如果是海马云和安通云，则先不断开，先去通过海马云sdk申请机器
            if (connectConfig.platformType == PlatformType.HAI_MA_PLAYER_CLOUD_GAME ||
                connectConfig.platformType == PlatformType.AN_TONG_PLAYER_CLOUD_GAME
            ) {
                // 前去申请海马云的机器
                val supplierEvent = SupplierEvent()
                supplierEvent.platformType = connectConfig.platformType
                supplierEvent.gameId = connectConfig.gameId

                if (connectConfig.platformType == PlatformType.HAI_MA_PLAYER_CLOUD_GAME) {
                    supplierEvent.hmcpPackageName = connectConfig.hmcpExtra?.packageName ?: ""
                } else {
                    supplierEvent.anTongPackageName = connectConfig.anTongExtra?.packageName ?: ""
                    supplierEvent.anTongPackageParams = connectConfig.anTongExtra?.param ?: ""
                }

                supplierEvent.archives = connectConfig.archives
                supplierEvent.eventType = SupplierEvent.REQUEST_HAI_MA_DEVICE
                EventBus.getDefault().post(supplierEvent)

                goodByte(REASON_GOODBYE_CLOSE_WS)
            } else {
                goodByte(REASON_GOODBYE_AFTER_CONNECT_IRDC)
            }
        }
    }

    /**
     * 断开调度中心连接
     */
    fun exitDispatch() {
        exitDispatch(REASON_GOODBYE_CLOSE_WS)
    }

    /**
     * 断开调度中心连接
     */
    fun exitDispatch(reason: String) {
        goodByte(reason)
    }

    private fun goodByte(reason: String) {
        goodByeReason = reason
        sendMessage(MobileirdcWebSocketData.getGoodByteEvent())
    }

    private fun closedByUser(closeCode: Int, closeReason: String) {
        Logger.i("${TAG}, closeCode: $closeCode closeReason: $closeReason")
        when (closeReason) {
            REASON_GOODBYE_CLOSE_WS -> {
                // 正常关闭websocket
            }

            REASON_EXIT_QUEUE -> {
                // 退出排队，如果海马云在排队，需要退出海马云
                exitHmcp()
            }

            REASON_GOODBYE_AFTER_CONNECT_IRDC -> {
                EventBus.getDefault().post(QueueDialogEvent(QueueDialogEventType.QUEUE_DIALOG_DISMISS))
                // 开始连接 irdc
                serverRoomManage.connectIRDC()
            }

            REASON_UN_EXPECT -> {
                EventBus.getDefault().post(ConnectFailedEvent(closeReason))
            }

            REASON_GOODBYE_RETRY_CONNECT -> {
                connectDispatch()
            }

            REASON_RUN_OUT_OF_TIME, REASON_EMPTY_DC_LIST -> {
                EventBus.getDefault().post(ConnectFailedEvent(closeReason))
            }

            else -> {}
        }
    }

    // 退出海马的sdk
    private fun exitHmcp() {
        HmcpSdk.onDestroy()
    }

    fun retryDispatch() {
        // 判断当前是否调度是否已经关闭，如果已经关闭了，则关闭海马云
        val socketState = disPatchCenterWebSocket?.state
        if (socketState == WebSocketState.OPEN) {
            exitDispatch(REASON_GOODBYE_RETRY_CONNECT)
        } else {
            HmcpSdk.onDestroy(HmcpSdk.TAG_RETRY_CONNECT)
        }
    }

    fun checkDisPatchConnect(): Boolean {
        val socketState = disPatchCenterWebSocket?.state
        return socketState == WebSocketState.OPEN
    }
}