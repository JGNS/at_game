package com.gamexigua.watermelon.core.data.repository

import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.event.SupplierEvent
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.common.constant.NetworkConstant
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.websocket.irdc.ServerRoomManage
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.database.entity.AnTongExtra
import com.gamexigua.watermelon.core.database.entity.CurrentConnectConfigEntity
import com.gamexigua.watermelon.core.database.entity.HmcpExtra
import com.gamexigua.watermelon.core.database.entity.insertCloudGameReconnectInfo
import com.gamexigua.watermelon.core.model.BaseResultV2
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.config.MachineDataBean
import com.gamexigua.watermelon.core.model.dispatch.CloudGameReconnectState
import com.gamexigua.watermelon.core.model.game.Archive
import com.gamexigua.watermelon.core.model.game.ArchiveResResp
import com.gamexigua.watermelon.core.model.game.ArchivesData
import com.gamexigua.watermelon.core.model.game.ConfigResp
import com.gamexigua.watermelon.core.model.game.GameInfo
import com.gamexigua.watermelon.core.model.game.GameSignBean
import com.gamexigua.watermelon.core.model.game.GameType
import com.gamexigua.watermelon.core.model.game.LastPlay
import com.gamexigua.watermelon.core.model.game.PlayTopGame
//import com.gamexigua.watermelon.core.model.user.UserKind
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.toRequestBody
import com.orhanobut.logger.Logger
import com.skydoves.sandwich.ApiResponse
import com.skydoves.sandwich.getOrNull
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import me.jessyan.retrofiturlmanager.RetrofitUrlManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import javax.inject.Inject

class GameDetailRepositoryImpl @Inject constructor(
    private val client: LePlayClient,
    private val configDao: CurrentConnectConfigDao,
    private val serverRoomManage: ServerRoomManage,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : GameDetailRepository {
    override fun getUserLast(onError: (String?) -> Unit): Flow<LastPlay> {
        return flow {
            val response = client.getUserLast(TokenManager.getToken()!!)
            response.suspendOnSuccess {
                if (data.code == 200 && data.data != null) {
                    emit(data.data!!)
                } else {
                    onError(data.message)
                }
            }
        }.flowOn(ioDispatcher)
    }

    override fun getArchive(gameId: String, onError: (String?) -> Unit): Flow<List<Archive>> {
        return flow {
            val requestBody = JSONObject().apply {
                put("gameID", gameId)
//                put("appendValue", "")
            }.toRequestBody("application/json".toMediaTypeOrNull())
            val response = client.getArchive(TokenManager.getToken()!!, requestBody)
            response.suspendOnSuccess {
                if (data.code == 200 && data.data != null) {
                    if (data.data!!.Code == 200) {
                        emit(data.data!!.list)
                    } else {
                        emit(mutableListOf<Archive>())
                    }
                } else {
                    onError(data.message)
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun getConfig(onError: (String?) -> Unit): Flow<ConfigResp> {
        return flow {
            val response = client.getConfig()
            response.suspendOnSuccess {
                if (data.code == 200 || data.data != null) {
                    emit(data.data!!)
                } else {
                    onError(data.message)
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }
    override fun getGameSign(gameId: String, onError: (String?) -> Unit): Flow<GameSignBean> {
        return flow {
            val requestBody = JSONObject().apply {
                put("gameID", gameId)
                put("clientType", "2")
//                put("appendValue", "")
            }.toRequestBody("application/json".toMediaTypeOrNull())
            val response = client.getGameSign(TokenManager.getToken()!!, requestBody)
            response.suspendOnSuccess {
                if (data.code == 200 || data.data != null) {
                    emit(data.data!!)
                } else {
                    onError(data.message)
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun getGameByGameId(gameId: String, onError: (String?) -> Unit) = flow {
        val response = client.getGameByGameId(gameId)
        response.suspendOnSuccess {
            if (data.code == 200 && data.data != null) {
                emit(data.data!!)
            } else {
                onError(data.message)
            }
        }.onFailure { onError(message()) }
    }.flowOn(ioDispatcher)

//    override suspend fun getCloudGameIsReconnect(): CloudGameReconnectState? {
//        val response = findReconnectGame()
//        return response.getOrNull()?.data
//    }

    override fun getCloudGameIsReconnect(onError: (String?) -> Unit) = flow {
        val response = findReconnectGame()
        response.suspendOnSuccess {
            if (data.code == 0 || data.data != null) {
                emit(data.data!!)
            } else {
                onError(data.message)
            }
        }.onFailure { onError(message()) }
    }.flowOn(ioDispatcher)

    private suspend fun findReconnectGame(): ApiResponse<BaseResultV2<CloudGameReconnectState?>> {
        val userId = UserManager.getUserInfo()?.userId ?: ""
        val requestBody = JSONObject().apply {
            put("user_id", userId)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        return client.findReconnectGame(requestBody)
    }

    /**
     * 重新连接设备
     */
    override suspend fun reconnectDevice(currentCloudGame: Game, onError: (String) -> Unit) =
        withContext(Dispatchers.IO) {
            val cloudGameReconnectState = findReconnectGame().getOrNull()?.data
            if (cloudGameReconnectState != null) {
                if (cloudGameReconnectState.gameId == currentCloudGame.ID) {
                    // 说明当前连接的机器是当前需要选择的游戏
                    val configId = cloudGameReconnectState.configId
                    val roomId = cloudGameReconnectState.roomId
                    val isCloudGame = cloudGameReconnectState.isCloudGame

                    val machineList = getMachineList(roomId)

                    val configDetail = machineList.firstOrNull {
                        it.configId == configId
                    }

                    val serverListBean = configDetail?.roomList?.firstOrNull()

                    if (serverListBean != null) {
                        serverListBean.configId = configId

                        // 如果是0的话,则说明是云电脑
                        if (isCloudGame != 0) {
                            val isHmcpServer = serverListBean.supplier == HmcpSdk.SUPPLIER
                            val isAnTongServer = serverListBean.supplier == AnTongSdk.SUPPLIER
                            val connectConfig = CurrentConnectConfigEntity()
                            connectConfig.insertCloudGameReconnectInfo(
                                cloudGameReconnectState,
                                serverListBean
                            )

                            if (isHmcpServer) {
                                connectConfig.hmcpExtra = HmcpExtra().apply {
                                    packageName = currentCloudGame.gamePath ?: ""
                                }
                            } else if (isAnTongServer) {
                                connectConfig.anTongExtra = AnTongExtra().apply {
                                    packageName = currentCloudGame.anTongGameID
                                    param = currentCloudGame.anTongParam
                                }
                            }

                            configDao.insertCurrentConnectConfig(connectConfig)
                            // 判断当前如果是海马云机器，则不进行重连
                            if (isHmcpServer || isAnTongServer) {
                                // 因为海马是不用连接机房的，所以需要控制一下
                                val supplierEvent = SupplierEvent()
                                if (isHmcpServer) {
                                    supplierEvent.platformType =
                                        PlatformType.HAI_MA_PLAYER_CLOUD_GAME
                                } else {
                                    supplierEvent.platformType =
                                        PlatformType.AN_TONG_PLAYER_CLOUD_GAME
                                }
                                supplierEvent.gameId = connectConfig.gameId
                                supplierEvent.hmcpPackageName =
                                    connectConfig.hmcpExtra?.packageName ?: ""
                                supplierEvent.anTongPackageName = currentCloudGame.anTongGameID
                                supplierEvent.anTongPackageParams = currentCloudGame.anTongParam
                                supplierEvent.eventType = SupplierEvent.REQUEST_HAI_MA_DEVICE
                                EventBus.getDefault().post(supplierEvent)
                            } else {
                                withContext(Dispatchers.Main) {
                                    serverRoomManage.connectIRDC()
                                }
                            }
                        } else {
                            onError("not current game")
                        }
                    } else {
                        onError("not current game")
                    }
                } else {
                    // 说明当前连接的不是当前需要选择的游戏,弹窗提示用户
                    onError("not current game")
                }
            } else {
                onError("重连机器异常")
            }
        }

    /**
     * 连接历史的机器
     */
    override suspend fun reconnectHistoryDevice(onError: (String) -> Unit) =
        withContext(Dispatchers.IO) {
//        val cloudGameReconnectState = findReconnectGame().getOrNull()?.data
//        if (cloudGameReconnectState != null) {
//            val gameId = cloudGameReconnectState.gameId
//            // 查找历史游戏信息
//            val game = client.getGameByGameId(gameId).getOrNull()?.data
//            if (game == null) {
//                onError("not current game3")
//                return@withContext
//            }
//
//            // 说明当前连接的机器是当前需要选择的游戏
//            val configId = cloudGameReconnectState.configId
//            val roomId = cloudGameReconnectState.roomId
//            val isCloudGame = cloudGameReconnectState.isCloudGame
//
//            val machineList = getMachineList(roomId)
//
//            val configDetail = machineList.firstOrNull {
//                it.configId == configId
//            }
//
//            val serverListBean = configDetail?.roomList?.firstOrNull()
//
//            if (serverListBean != null) {
//                serverListBean.configId = configId
//
//                // 如果是0的话,则说明是云电脑
//                if (isCloudGame != 0) {
//                    val connectConfig = CurrentConnectConfigEntity()
//                    connectConfig.insertCloudGameReconnectInfo(cloudGameReconnectState, serverListBean)
//                    connectConfig.hmcpExtra = HmcpExtra().apply {
//                        packageName = game.gamePath ?: ""
//                    }
//                    connectConfig.anTongExtra = AnTongExtra().apply {
//                        packageName = game.anTongGameID
//                        param = game.anTongParam
//                    }
//                    configDao.insertCurrentConnectConfig(connectConfig)
//
//                    val supplier = serverListBean.supplier
//                    if (supplier == HmcpSdk.SUPPLIER) {
//                        val supplierEvent = SupplierEvent()
//                        supplierEvent.platformType = PlatformType.HAI_MA_PLAYER_CLOUD_GAME
//                        supplierEvent.gameId = connectConfig.gameId
//                        supplierEvent.hmcpPackageName = connectConfig.hmcpExtra?.packageName ?: ""
//                        supplierEvent.anTongPackageName = connectConfig.anTongExtra?.packageName ?: ""
//                        supplierEvent.anTongPackageParams = connectConfig.anTongExtra?.param ?: ""
//                        supplierEvent.eventType = SupplierEvent.REQUEST_HAI_MA_DEVICE
//                        EventBus.getDefault().post(supplierEvent)
//                    } else {
//                        withContext(Dispatchers.Main) {
//                            serverRoomManage.connectIRDC()
//                        }
//                    }
//                } else {
//                    onError("not current game3")
//                }
//            } else {
//                onError("not current game2")
//            }
//        } else {
//            // 说明当前连接的不是当前需要选择的游戏,弹窗提示用户
//            onError("not current game1")
//        }
        }

    override suspend fun logoutDevice(onError: (Int) -> Unit) = flow {
        // 获取重连机器
        val cloudGameReconnectState = findReconnectGame().getOrNull()?.data
        if (cloudGameReconnectState != null) {
            val serverList = getMachineList(cloudGameReconnectState.roomId).first().roomList.first()
            val roomIp = serverList.wsAddress.split(":").first()
            val userId = cloudGameReconnectState.userId

            // 修改 Retrofit 的baseurl
            RetrofitUrlManager.getInstance().putDomain("LogoutRemote", "http://$roomIp:11111")

            val requestBody = JSONObject().apply {
                put("hostname", userId)
                put("token", TokenManager.getToken())
                put("is_cloud_game", true)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client
                .logoutRemote(requestBody)
                .suspendOnSuccess {
                    emit(data)
                }
                .onFailure {
                    onError(-1)
                }
        } else {
            // 说明机器已经释放了
            onError(-2)
        }
    }

    private suspend fun getMachineList(roomId: Int = 0): List<MachineDataBean> {
        val machJsonConfig = JSONObject().apply {
            put("dev_type", "android")
            put("type", 1)
            put("platform", "android")
        }

        if (roomId != 0) {
            machJsonConfig.put("roomId", roomId)
        }

        val requestBody = machJsonConfig.toRequestBody("application/json".toMediaTypeOrNull())

        return client.getMachineList(requestBody).getOrNull()?.data ?: emptyList()
    }

    /**
     * 根据键盘ID获取键盘的数据
     */
    override suspend fun getKeyboardById(keyBoardId: Int, onError: (String) -> Unit): Flow<String> {
        return flow {
            val requestBody = JSONObject().apply {
                put("id", keyBoardId)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.getKeyboardById(requestBody).suspendOnSuccess {
                val keyboard = data.data?.keyboard ?: ""
                if (keyboard.isNotEmpty()) {
                    emit(keyboard)
                } else {
                    onError("keyboard not fond")
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun getPlayTop(): Flow<List<PlayTopGame>> {
        return flow {
            val requestBody = JSONObject().apply {
                put("count", 10)
                put("page", 0)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.getPlayTop(requestBody).suspendOnSuccess {
                val playTopGames = data.data?.data ?: arrayListOf()
                // 筛选，如果是 vip 游戏则普通用户不可见
                val isPayUser = false
//                val isPayUser = UserManager.getUserInfo()?.isPayUser() ?: false
                emit(playTopGames.filter { playTopGame ->
                    return@filter isPayUser || playTopGame.svip != "svip"
                })
            }.onFailure {
                Logger.i(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun searchGame(
        type: String,
        keyword: String,
        pageCount: Int,
        onError: (String) -> Unit
    ) =
        searchGameForType(type = type, keyword = keyword, pageCount = pageCount, onError = onError)

    //获取游戏标签
    override fun getGameType(onError: (String) -> Unit): Flow<List<String>> {
        return flow {
            client.getGameTypes().suspendOnSuccess {
                if (data.code == 200 && data.data != null) {
                    emit(data.data?.tags.orEmpty())
                }
            }.onFailure {
                onError(NetworkConstant.NETWORK_ERROR)
            }
        }.flowOn(ioDispatcher)
    }

    //根据标签获取游戏和分页
    override fun searchGameForType(
        type: String,
        keyword: String,
        pageCount: Int,
        onError: (String) -> Unit
    ) = flow {
        client.getGameList(pageCount, 100, type, keyword).suspendOnSuccess {
            if (data.code == 200) {
                emit(data.data?.list ?: emptyList<GameInfo>())
            } else {
                onError(data.message)
            }
        }.onFailure {
            onError(NetworkConstant.NETWORK_ERROR)
        }
    }.flowOn(ioDispatcher)

    override fun getProductByGameId(gameId: Int): Flow<Boolean> {
        return flow {
            val requestBody = JSONObject().apply {
                put("first_type", 99)
                put("game_id", gameId)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.getProductByGameId(requestBody).suspendOnSuccess {
                if (data.code == 0) {
                    data.data?.firstOrNull()?.let { productByGameId ->
                        val sharkCdkVersionInfo = productByGameId.getSharkVersionInfo()
                        val result = sharkCdkVersionInfo.minByOrNull { versionInfoBean ->
                            versionInfoBean.price.toDouble()
                        }

                        emit(result != null)
                    }
                }
            }

        }.flowOn(ioDispatcher)
    }

    override suspend fun addOftenGame() {
        withContext(ioDispatcher) {
            val userInfo = UserManager.getUserInfo()
            val userId = userInfo?.userId ?: ""
            val channel = ""
            val source = 1

            val gameId = configDao.getCurrentConnectConfig().gameId

            // 这里需要的是游戏的登录方式, 暂时全部都是免号登录吧
            val loginMode = "no_account_path"

            client.addOftenGame(userId, gameId, channel, loginMode, source)
                .suspendOnSuccess {
                    if (data.code == 0) {
                        Logger.i("add often game success")
                    } else {
                        Logger.i("add often game failed ${data.message}")
                    }
                }.onFailure {
                    val errorMessage = message()
                    Logger.i("add often game failed $errorMessage")
                }
        }
    }

    override suspend fun requestHmcpAnTongConfig(gameId: Int): ArchivesData? {
        return withContext(ioDispatcher) {
            val requestBody = JSONObject().apply {
                put("game_id", gameId)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            // 当前游戏是否玩过
            val hasRecord = client.gameHasRecord(requestBody).getOrNull()?.data?.hasRecord ?: false
            val userId = UserManager.getUserInfo()?.userId ?: ""

            var isNew = 0
            if (!hasRecord) {
                isNew = 1
            }

            val archivesRequestBody = JSONObject().apply {
                put("userId", userId)
                put("gameId", gameId.toString())
                put("isNew", isNew)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            return@withContext client.get3AArchivesLast(archivesRequestBody).getOrNull()?.data
        }
    }
}