package com.gamexigua.watermelon.control.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blankj.utilcode.util.FileIOUtils
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.ResourceUtils
import com.blankj.utilcode.util.ThreadUtils
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.data.repository.GameDetailRepository
import com.gamexigua.watermelon.core.data.repository.control.KaoPuYunRepository
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.dispatch.LogoutRemoteBean
import com.orhanobut.logger.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KaoPuYunActivityViewModel @Inject constructor(
    private val kaoPuYunRepository: KaoPuYunRepository,
    private val detailRepository: GameDetailRepository,
) : ViewModel() {

    /**
     * 当前使用的键盘类型
     * 0: 键盘
     * 1: 手柄
     * 2: 自定义键盘
     */
    var keyKind = -1

    /**
     * 当前使用的鼠标类型
     * 0: 触屏
     * 1: 鼠标点击
     * 2: 滑屏模式
     */
    var mouseType = 1

    private val _gameLiveData = MutableLiveData<Game>()
    val gameLiveData: LiveData<Game>
        get() = _gameLiveData

    private val _stopGameStateLiveData = MutableLiveData<Boolean>()
    val stopGameStateLiveData: LiveData<Boolean>
        get() = _stopGameStateLiveData

    private val _stopGameEventLiveData = MutableLiveData<String>()
    val stopGameEventLiveData: LiveData<String>
        get() = _stopGameEventLiveData

    private val _gameSettingEventLiveData = MutableLiveData<GameSettingEvent>()
    val gameSettingEventLiveData: LiveData<GameSettingEvent>
        get() = _gameSettingEventLiveData

    private val _remoteEventLiveData = MutableLiveData<String>()
    val remoteEventLiveData: LiveData<String>
        get() = _remoteEventLiveData

    private val _currentSelectKeyboard = MutableLiveData<String>()
    val currentSelectKeyboard: LiveData<String>
        get() = _currentSelectKeyboard

    fun getCurrentGameInfo() {
//        viewModelScope.launch {
//            val gameId = kotlin.runCatching {
//                kaoPuYunRepository.getCurrentGameId()
//            }.getOrDefault(0)
//            detailRepository.getGameByGameId(
//                gameId,
//                onError = {
//                    Logger.i("it: $it")
//                }).collect { result ->
//                _gameLiveData.value = result
//            }
//        }
    }

    fun setStopGameState(hangupState: Boolean) {
        if (ThreadUtils.isMainThread()) {
            _stopGameStateLiveData.value = hangupState
        } else {
            _stopGameStateLiveData.postValue(hangupState)
        }
    }

    fun setStopGameEvent(stopGameEvent: String) {
        Logger.i("kpu stop game event: $stopGameEvent")
        if (ThreadUtils.isMainThread()) {
            _stopGameEventLiveData.value = stopGameEvent
        } else {
            _stopGameEventLiveData.postValue(stopGameEvent)
        }
    }

    fun setRemoteEvent(remoteEvent: String) {
        Logger.i("setRemoteEvent: $remoteEvent")
        if (ThreadUtils.isMainThread()) {
            _remoteEventLiveData.value = remoteEvent
        } else {
            _remoteEventLiveData.postValue(remoteEvent)
        }
    }

    //0: 键盘
    //1: 手柄
    //2: 自定义键盘
    fun setKeyBoardAndType(keyKind: Int) {
        if (keyKind == 1) {
            this.keyKind = keyKind
            _currentSelectKeyboard.value = "xbox"
        } else if (keyKind == 0) {
            AnTongSdk.gameBean?.keyboard?.let {
                this@KaoPuYunActivityViewModel.keyKind = keyKind
                _currentSelectKeyboard.value = it
            }
        }
    }

    fun getCurrentCloudGameKeyboard(keyBoardId: Int, keyKind: Int) {
        if (keyKind == 1) {
            this.keyKind = keyKind
            _currentSelectKeyboard.value = "xbox"
        } else {
            viewModelScope.launch {
                detailRepository.getKeyboardById(keyBoardId) { errorInfo ->
                    Logger.i(errorInfo)
                }.collect { keyBoard ->
                    // 代表现在获取到了键盘的数据, 需要保存现在键盘的状态
                    this@KaoPuYunActivityViewModel.keyKind = keyKind
                    _currentSelectKeyboard.value = keyBoard
                }
            }
        }
    }


    fun setKeyboard(keyKind: Int) {
        // 先看一下默认有没有设置手柄或者键盘
//        val currentGame = _gameLiveData.value
//        currentGame ?: return
//
//        this@KaoPuYunActivityViewModel.keyKind = keyKind
//        val keyBoardId = currentGame.keyBoardId ?: 0
//        val handleId = currentGame.handleId ?: 0
//        viewModelScope.launch {
//            if (keyKind == 0) {
//                detailRepository.getKeyboardById(keyBoardId) { errorInfo ->
//                    Logger.i(errorInfo)
//                    // 没有找到键盘, 使用app默认自带的键盘
//                    // val keyboardConfig = ResourceUtils.readAssets2String("lol_5v5.cfg")
//                    // _currentSelectKeyboard.postValue(keyboardConfig)
//                }.collect { keyBoard ->
//                    _currentSelectKeyboard.value = keyBoard
//                }
//            } else if (keyKind == 1) {
//                _currentSelectKeyboard.value = "xbox"
//            }
//        }

//        _currentSelectKeyboard.value = "xbox"
    }

    fun customGamePadExists(): Boolean {
        val customKeyboardPath = kaoPuYunRepository.getCustomKeyboardPath()
        return FileUtils.isFileExists(customKeyboardPath)
    }

    fun setCustomGamepad() {
        this@KaoPuYunActivityViewModel.keyKind = 2
        val customKeyboardPath = kaoPuYunRepository.getCustomKeyboardPath()
        val customKeyboard = FileIOUtils.readFile2String(customKeyboardPath)
        _currentSelectKeyboard.value = customKeyboard
    }

    fun setGameSettingEvent(settingEvent: GameSettingEvent) {
        if (ThreadUtils.isMainThread()) {
            _gameSettingEventLiveData.value = settingEvent
        } else {
            _gameSettingEventLiveData.postValue(settingEvent)
        }
    }

    //最近游玩的游戏
    fun addOftenGame() {
        viewModelScope.launch {
            detailRepository.addOftenGame()
        }
    }

    suspend fun logoutDevice(onError: (Int) -> Unit): Flow<LogoutRemoteBean> {
        return detailRepository.logoutDevice(onError)
    }

    fun sendRestartGame() {
//        WhaleCloud.getInstance().sendRestartGame("", true)
    }

    /**
     * 设置默认的手柄
     */
    fun setDefaultHandle() {
        val readAssets2String = ResourceUtils.readAssets2String("xbox.cfg")
        _currentSelectKeyboard.value = readAssets2String
    }
}

const val EVENT_STOP_GAME_HANGUP_SUCCESS = "stop_game_hangup_success"
const val EVENT_STOP_GAME_HANGUP_FAILED = "stop_game_hangup_failed"
const val EVENT_STOP_GAME_GET_OFF = "stop_game_get_off"
const val EVENT_SDK_INIT_FAILED = "event_sdk_init_failed"
const val EVENT_GAME_START_FAILED = "event_game_start_failed"
const val EVENT_CHECK_USER_ONLINE = "event_check_User_Online"
const val EVENT_PAY = "event_pay"