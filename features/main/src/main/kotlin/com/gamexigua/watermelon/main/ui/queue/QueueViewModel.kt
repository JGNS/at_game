package com.gamexigua.watermelon.main.ui.queue

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.base.mobileirdc.manage.MobileirdcWebSocketData
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.DispatchRepository
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QueueViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val dispatchRepository: DispatchRepository,
) : ViewModel() {

    var fastQueueAdvertisingSpace: PayEntranceAppBean? = null
    private val _refreshState = MutableLiveData<Boolean>()
    val refreshState: LiveData<Boolean> = _refreshState

    /**
     * 获取秒进通道广告位状态
     */
    fun getFastQueueAdvertisingSpaceState() {
        viewModelScope.launch {
            userRepository.getPayEntranceApp(PayEntrancePosition.FAST_QUEUE).collect {
                fastQueueAdvertisingSpace = it
            }
        }
    }

    fun useFastQueueProp() {
        val token = TokenManager.getToken() ?: ""
        val userId = UserManager.getUserInfo()?.userId ?: ""
        val useFastQueuePropMessage = MobileirdcWebSocketData.useFastQueueProp(token, userId)
        dispatchRepository.sendMessage(useFastQueuePropMessage)
    }

    fun sendOntrialEvent() {
        val ontrialEvent = MobileirdcWebSocketData.getOntrialEvent()
        dispatchRepository.sendMessage(ontrialEvent)
    }

    /**
     * @param isForzen
     *  true 冻结排队, 不会分配机器
     *  false 解冻
     */
    fun sendFrozenQueueStatus(isForzen: Boolean) {
        val forzenQueueStatusEvent = MobileirdcWebSocketData.getForzenQueueStatusEvent(isForzen)
        dispatchRepository.sendMessage(forzenQueueStatusEvent)
    }

    /**
     * 使用游戏时长进入游戏,专供免费时长渠道包使用
     */
    fun useDurationFastPlay() {
        val token = TokenManager.getToken() ?: ""
        val userId = UserManager.getUserInfo()?.userId ?: ""
        val playGame = MobileirdcWebSocketData.getPlayGame(token = token, userId = userId)
        dispatchRepository.sendMessage(playGame)
    }


    /**
     * 刷新用户信息
     */
    fun refreshUserInfo(refresh: Boolean = false) {
        val token = TokenManager.getToken()
        if (!token.isNullOrEmpty()) {
            viewModelScope.launch {
                userRepository.getUserInfo(token) {
                    // error
                }.collect {
                    if (!refresh) {
                        // 更新成功，去发起调度重连
                        _refreshState.value = true
                    }
                }
            }
        }
    }

    fun checkDisPatchConnect(): Boolean {
        return dispatchRepository.checkDisPatchConnect()
    }
}