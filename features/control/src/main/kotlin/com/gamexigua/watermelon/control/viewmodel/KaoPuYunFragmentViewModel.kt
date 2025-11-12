package com.gamexigua.watermelon.control.viewmodel

import android.os.SystemClock
import android.view.KeyEvent
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blankj.utilcode.util.FileIOUtils
import com.blankj.utilcode.util.FileUtils
import com.gamexigua.watermelon.core.common.constant.RemoteConfig
import com.gamexigua.watermelon.core.common.manage.ScreenSettingManage
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.control.KaoPuYunRepository
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepository
import com.gamexigua.watermelon.core.model.config.UseDetailData
import com.orhanobut.logger.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KaoPuYunFragmentViewModel @Inject constructor(
    private val kaoPuYunRepository: KaoPuYunRepository,
    private val remoteRepository: RemoteRepository
) : ViewModel() {

//    private val tController = tController(0)
    private var leftStickX = 0
    private var leftStickY = 0

    private var rightStickX = 0
    private var rightStickY = 0

    private var bLeftTrigger = 0
    private var bRightTrigger = 0
    private var buttonFlags = 0

    val usedDetailLiveData: MutableLiveData<UseDetailData> = MutableLiveData()

    fun getKaoPuToken(): String {
        return kotlin.runCatching {
            kaoPuYunRepository.getKaoPuToken()
        }.getOrElse { "" }
    }

    fun getUserId(): String {
        return UserManager.getUserInfo()?.userId ?: ""
    }

    fun getKaoPuYunChannelID(): String {
        return UserManager.getUserInfo()?.userId ?: ""
    }

    fun isReconnect(): Boolean {
        return kotlin.runCatching {
            kaoPuYunRepository.isReconnect()
        }.getOrElse { false }
    }

    fun getKaoPuSession(): String {
        return kotlin.runCatching {
            kaoPuYunRepository.getKaoPuSession()
        }.getOrElse { "" }
    }

    fun distinguishKey(keyValue: Int, isDown: Boolean) {
        val nowTime = SystemClock.uptimeMillis()
        if (isDown) {
            val keyEvent = KeyEvent(nowTime, nowTime, KeyEvent.ACTION_DOWN, keyValue, 0)
//            WhaleCloud.getInstance().sendKeyBoardStatus(keyEvent)
        } else {
            val keyEvent = KeyEvent(nowTime, nowTime, KeyEvent.ACTION_UP, keyValue, 0)
//            WhaleCloud.getInstance().sendKeyBoardStatus(keyEvent)
        }
    }

    private fun kaoPuHandleEvent() {
//        tController.LX = leftStickX.toShort()
//        tController.LY = leftStickY.toShort()
//        tController.RX = rightStickX.toShort()
//        tController.RY = rightStickY.toShort()
//        tController.bLeftTrigger = bLeftTrigger.toByte()
//        tController.bRightTrigger = bRightTrigger.toByte()
//
//        tController.wButtons = buttonFlags.toShort()
//        WhaleCloud.getInstance().sendGamepadStatus(tController)
    }


    fun onGamepadKey(key: Int, down: Boolean) {
        buttonFlags = if (down) {
            buttonFlags or key
        } else {
            buttonFlags and key.inv()
        }

        kaoPuHandleEvent()
    }

    /**
     * 设置默认的屏幕设置
     */
    fun setDefaultScreenSetting() {
        val fps = ScreenSettingManage.getFps()
        val resolution = ScreenSettingManage.getResolution()
        val level = getKPYScreenLevel(fps = fps, resolution = resolution)

        Logger.i("fps: $fps resolution: $resolution level: $level")

        kaoPuYunRepository.changeResolutionOrFps(level)
    }

    /**
     * 修改fps
     */
    fun changeFps(fps: Int) {
        // 获取分辨率
        val resolution = ScreenSettingManage.getResolution()
        val level = getKPYScreenLevel(fps = fps, resolution = resolution)

        Logger.i("fps: $fps resolution: $resolution level: $level")

        kaoPuYunRepository.changeResolutionOrFps(level)
    }

    /**
     * 修改分辨率
     */
    fun changeResolution(resolution: Int) {
        val fps = ScreenSettingManage.getFps()
        val level = getKPYScreenLevel(fps = fps, resolution = resolution)

        Logger.i("fps: $fps resolution: $resolution level: $level")

        kaoPuYunRepository.changeResolutionOrFps(level)
    }

    /**
     * 靠谱云无法修改单独的fps或者分辨率,需要组合到一起生成一个level
     */
    private fun getKPYScreenLevel(fps: Int, resolution: Int): Int {
        var level = 0
        if (fps == RemoteConfig.FPS_30) {
            if (resolution == RemoteConfig.RESOLUTION_1920) {
                level = 3
            } else if (resolution == RemoteConfig.RESOLUTION_1280) {
                level = 1
            }

        } else if (fps == RemoteConfig.FPS_60) {
            if (resolution == RemoteConfig.RESOLUTION_1920) {
                level = 5
            } else if (resolution == RemoteConfig.RESOLUTION_1280) {
                level = 2
            }
        }

        return level
    }

    /**
     * 获取机房信息
     */
    fun getKaoPuYunChannelId(onError: (String) -> Unit): Flow<String> {
        return kaoPuYunRepository.getKaoPuYunChannelID(onError)
    }

    fun saveCustomKeyboard(str: String) {
        val customKeyboardPath = kaoPuYunRepository.getCustomKeyboardPath()

        // 如果存在则先删除
        if (FileUtils.isFileExists(customKeyboardPath)) {
            FileUtils.delete(customKeyboardPath)
        }

        FileIOUtils.writeFileFromString(customKeyboardPath, str)
    }

    fun getCustomGamePadCfg(): String {
        val customKeyboardPath = kaoPuYunRepository.getCustomKeyboardPath()
        if (!FileUtils.isFileExists(customKeyboardPath)) {
            return ""
        }
        return FileIOUtils.readFile2String(customKeyboardPath)
    }

    /**
     * 获取使用详情数据
     */
    fun getUserControlInfo() {
        viewModelScope.launch {
            remoteRepository.getUserDetail().collect { useDetailData ->
                usedDetailLiveData.value = useDetailData
            }
        }
    }

    /**
     * 这里点击了暂时离开，某种意义来说，这里也应该是挂机
     */
    fun leaveTemporarily(time: Int) {
        kaoPuYunRepository.leaveTemporarily(time)
    }
}