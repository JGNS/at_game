package com.gamexigua.watermelon.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.DispatchRepository
import com.gamexigua.watermelon.core.data.repository.GameDetailRepository
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.game.Archive
import com.gamexigua.watermelon.core.model.game.ArchivesResult
import com.gamexigua.watermelon.core.model.game.ConfigResp
import com.gamexigua.watermelon.core.model.game.GameBean
import com.gamexigua.watermelon.core.model.game.LastPlay
import com.gamexigua.watermelon.core.model.game.SignInfo
import com.gamexigua.watermelon.core.model.login.UserInfo
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.orhanobut.logger.Logger
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class GameDetailViewModel @AssistedInject constructor(
    private val detailRepository: GameDetailRepository,
    private val dispatchRepository: DispatchRepository,
    private val userRepository: UserRepository,
    @Assisted private val gameId: String
) : ViewModel() {

    private val _gameLiveData = MutableLiveData<GameBean>()
    val gameLiveData: LiveData<GameBean>
        get() = _gameLiveData
    private val _gameSignFlow = MutableSharedFlow<SignInfo>()
    val gameSignFlow = _gameSignFlow.asSharedFlow()
//    private val _archiveFlow = MutableSharedFlow<List<Archive>>()
//    val archiveFlow = _archiveFlow.asSharedFlow()

    private val _lastPlayFlow = MutableSharedFlow<LastPlay?>()
    val lastPlayFlow = _lastPlayFlow.asSharedFlow()

    private val _configFlow = MutableSharedFlow<ConfigResp>()
    val configFlow = _configFlow.asSharedFlow()

    /**
     * 1. 说明有重连机器
     * 2. 说明没有重连的机器
     * 3. 需要显式是否重连其他机器的游戏
     */
    private val _reconnectState = MutableLiveData<Int>()
    val reconnectState: LiveData<Int>
        get() = _reconnectState

    private val _loadingState = MutableLiveData<LoadingState>()
    val loadingState: LiveData<LoadingState>
        get() = _loadingState

    init {
        getGameDetail()
        // 查找是否有历史连接
//        getCloudGameIsReconnect()
    }

    private fun getGameDetail() {
        viewModelScope.launch {
            detailRepository.getGameByGameId(
                gameId,
                onError = {
                    Logger.e("it: $it")
                }).collect { result ->
                _gameLiveData.value = result
            }
        }
    }

//    fun getArchive(gameId: String) {
//        viewModelScope.launch {
//            detailRepository.getArchive(gameId, onError = { error ->
//                Logger.i("gameDetail getArchive error： $error")
//            }).collect { archivesList ->
//                Logger.i("gameDetail getArchive： ${archivesList}")
//                _archiveFlow.emit(archivesList)
//            }.runCatching {
//                _archiveFlow.emit(mutableListOf<Archive>())
//            }
//        }
//    }

    fun getConfig() {
        viewModelScope.launch {
            detailRepository.getConfig { onError ->
                Logger.i("gameDetail getConfig error： $onError")
            }.collect { config ->
                Logger.i("gameDetail getConfig： ${config}")
                _configFlow.emit(config)
            }
        }
    }

    fun getGameSign() {
        viewModelScope.launch {
            detailRepository.getGameSign(gameId, onError = { error ->
                Logger.i("gameDetail getGameSign error： $error")
            }).collect { gameSignBean ->
                var info = gameSignBean.info
                Logger.i("gameDetail getGameSign： ${info}")
                _gameSignFlow.emit(info)
            }
        }
    }

    fun getUserLast() {
        viewModelScope.launch {
            detailRepository.getUserLast({ error ->
                Logger.i("gameDetail getUserLast error： $error")

            }).collect { lastPlay ->
                Logger.i("gameDetail getUserLast： ${lastPlay}")
                _lastPlayFlow.emit(lastPlay)
            }.runCatching {
                _lastPlayFlow.emit(null)
            }
        }
    }

    /**
     * 点击了秒玩
     */
    fun fastPlay() {
//        viewModelScope.launch {
//            val gameReconnectState = detailRepository.getCloudGameIsReconnect()
//            if (gameReconnectState != null) {
//                _reconnectState.postValue(3)
//                return@launch
//            }
//
//            dispatchRepository.getDispatchList { error ->
//                Logger.i("error： $error")
//                // 需要提示获取调度配置异常
//                _loadingState.postValue(LoadingState(false, "获取连接配置异常"))
//            }.collect { dispatch ->
//                // 这里插入海马云和安通的配置获取
//                val archivesData = detailRepository.requestHmcpAnTongConfig(gameId)
//                val archivesCode = archivesData?.code
//                val currentCloudGame = gameLiveData.value
//                if (archivesCode == ArchivesResult.ARCHIVES_UPLOADING) {
//                    _loadingState.postValue(LoadingState(false, "本游戏存档上传中，请切换游戏或稍后进入游戏"))
//                } else if (currentCloudGame != null) {
//                    // 发起调度连接
//                    dispatchRepository.connectDispatch(currentCloudGame, dispatch, archivesData)
//                } else {
//                    _loadingState.postValue(LoadingState(false, "获取连接配置异常"))
//                }
//            }
//        }
    }

    fun getCloudGameIsReconnect() {
        viewModelScope.launch {
            detailRepository.getCloudGameIsReconnect {
                _reconnectState.postValue(2)
            }.collect { state ->
//                if (state.gameId == gameId) {
//                    _reconnectState.value = 1
//                } else {
//                    _reconnectState.value = 2
//                }
            }
        }
    }

    /**
     * 重新连接机器
     */
    fun reconnectDevice() {
        viewModelScope.launch {
            runCatching {
                val currentCloudGame = gameLiveData.value
                if (currentCloudGame != null) {
//                    detailRepository.reconnectDevice(currentCloudGame) { errorInfo ->
//                        _loadingState.postValue(LoadingState(false, errorInfo))
//                        // 这里需要重置重连的状态，如果失败的情况下，
//                        _reconnectState.value = 2
//                    }
                } else {
                    _loadingState.value = LoadingState(false, "重连失败")
                }
            }.onFailure {
                _loadingState.postValue(LoadingState(false, "重连失败"))
            }
        }
    }

    /**
     * 重新连接机器
     */
    fun reconnectHistoryDevice() {
        viewModelScope.launch {
            runCatching {
                val currentCloudGame = gameLiveData.value
                if (currentCloudGame != null) {
                    detailRepository.reconnectHistoryDevice() { errorInfo ->
                        _loadingState.postValue(LoadingState(false, errorInfo))
                    }
                } else {
                    _loadingState.value = LoadingState(false, "重连失败")
                }
            }.onFailure {
                _loadingState.postValue(LoadingState(false, "重连失败"))
            }
        }
    }

    /**
     * 注销机器
     */
    fun logoutDevice() {
        viewModelScope.launch {
            runCatching {
                detailRepository.logoutDevice(onError = {
                    // 状态码
                    _loadingState.postValue(LoadingState(false, "注销失败"))
                }).collect { logoutRemoteResult ->
                    if (logoutRemoteResult.code == 1) {
                        // 下机成功,重新刷新一下重连的状态
                        _loadingState.value = (LoadingState(false, "注销成功"))
                        delay(100)
                        _reconnectState.value = 2
                    } else {
                        _loadingState.value = (LoadingState(false, "注销失败"))
                        // 下机失败,重新刷新一下重连的状态
                        getCloudGameIsReconnect()
                    }
                }
            }.onFailure {
                // 下机失败
                _loadingState.postValue(LoadingState(false, "注销失败"))
            }
        }
    }

    /**
     * 注销线上的机器,然后在连接最新的游戏
     */
    fun switchDevices() {
        viewModelScope.launch(Dispatchers.IO) {
            runBlocking {
                detailRepository.logoutDevice { errorInfo ->
                    Logger.i("errorInfo: $errorInfo")
                }.singleOrNull()
            }
            // 开始连接最新的机器
            fastPlay()
        }
    }

//    fun getProductByGameId(): Flow<Boolean> {
//        return detailRepository.getProductByGameId(gameId)
//    }

    // 检测当前的防沉迷状态，如果当前用户已经实名过，则不再校验
    fun checkUserAuthentication(authStatus: (status: Boolean) -> Unit) {
        val userInfo = UserManager.getUserInfo()
        if (userInfo != null && userInfo.idCard.isNotEmpty()) {
            authStatus(true)
            return
        }
        viewModelScope.launch {
            userRepository.checkUserAuthentication(
                userInfo!!.realName,
                userInfo.idCard,
                onFailure = {
                    runBlocking(Dispatchers.Main) {
                        authStatus(true)
                    }
                }).collect { any ->
                Logger.i("实名认证结束")
                authStatus(true)
//                if (preventIndulgeInfo.status != 2 && preventIndulgeInfo.indulgeType != 1) {
//                    // 代表开启了防沉迷，需要用户自己去实名认证
//                    authStatus(false)
//                } else {
//                    authStatus(true)
//                }
            }
        }
    }

    @dagger.assisted.AssistedFactory
    interface AssistedFactory {
        fun create(gameId: String): GameDetailViewModel
    }

    companion object {
        fun provideFactory(
            assistedFactory: AssistedFactory,
            gameId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return assistedFactory.create(gameId) as T
            }
        }
    }

    fun getUserInfo() {
        val token = TokenManager.getToken()
        if (!token.isNullOrEmpty()) {
            viewModelScope.launch {
                userRepository.getUserInfo(token) {
                }.collect { userInfo ->
                    UserManager.saveUserInfo(userInfo)
                }
            }
        }
    }

    fun setReconnectState(reconnectValue: Int) {
        _reconnectState.value = reconnectValue
    }

    fun refreshUserInfo() {
        val token = TokenManager.getToken()
        if (!token.isNullOrEmpty()) {
            viewModelScope.launch {
                userRepository.getUserInfo(token) {
                    // 无需实现
                }
            }
        }
    }
}

data class LoadingState(
    val loadingDialogShow: Boolean,
    val message: String = ""
)
