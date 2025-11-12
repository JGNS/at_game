package com.gamexigua.watermelon.main.ui.web

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.base.utils.SuspensionWindowConfig
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.pay.PayDto
import com.hjq.window.EasyWindow
import com.orhanobut.logger.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class WebViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    private var rotationQueryOrderJob: Job? = null

    /**
     * 查询订单是否支付成功
     * 轮训
     */
    private val _queryOrderIsPaySuccess = MutableLiveData<JSONObject>()
    val queryOrderIsPaySuccess: LiveData<JSONObject>
        get() = _queryOrderIsPaySuccess

    /**
     * 刷新用户信息
     */
    fun refreshUserInfo() {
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

    fun rotationQueryOrderState(orderJSONObject: JSONObject) {
        rotationQueryOrderJob = viewModelScope.launch {
            var isPaySuccess = false
            val orderNumber = orderJSONObject.getString("order_no")

            userRepository.queryOrderState(orderNumber) { errorInfo ->
                Logger.i("errorInfo: $errorInfo")
                isPaySuccess = false
            }.collect { payOrderInfo ->
                val orderStatus = payOrderInfo.orderStatus
                isPaySuccess = orderStatus == 2
                // TODO:// 上报给抖音或者其他平台

                // 判断首充是否购买完成，如果首充购买完成，则关闭悬浮球广告位
                checkFirstPayAndFloatWindowProduct()
            }

            orderJSONObject.put("isPaySuccess", isPaySuccess)
            _queryOrderIsPaySuccess.value = orderJSONObject
        }
    }

    private fun checkFirstPayAndFloatWindowProduct() {
        viewModelScope.launch {
            // 先检查首充
            val fistPayOrderState = userRepository.getPayEntranceOrderStatus(PayEntrancePosition.FIRST_PAY)
            if (fistPayOrderState) {
                // 关闭悬浮球
                SuspensionWindowConfig.clear()
                EasyWindow.cancelByTag(SuspensionWindowConfig.TAG)
                return@launch
            }

            val suspensionWindowOrderState = userRepository.getPayEntranceOrderStatus(PayEntrancePosition.SUSPENSION_WINDOW)
            if (suspensionWindowOrderState) {
                // 关闭悬浮球
                SuspensionWindowConfig.clear()
                EasyWindow.cancelByTag(SuspensionWindowConfig.TAG)
                return@launch
            }
        }
    }

    /**
     * 取消轮询查询订单是否支付的情况
     */
    fun cancelRotationQueryOrderJob() {
        rotationQueryOrderJob?.cancel()
        rotationQueryOrderJob = null
    }

    fun everyDaySign(signSuccess: () -> Unit) {
        viewModelScope.launch {
            userRepository.everyDaySign(2).collect { resultCode ->
                if (resultCode == 0) {
                    // 签到成功, 刷新任务中心网页
                    // 刷新用户信息
                    refreshUserInfo()
                    signSuccess()
                }
            }
        }
    }

    fun appPay(paramsInfo: JSONObject, onError: (String) -> Unit): Flow<PayDto> {
        return userRepository.appPay(paramsInfo, onError)
    }

    override fun onCleared() {
        cancelRotationQueryOrderJob()
        super.onCleared()
    }
}