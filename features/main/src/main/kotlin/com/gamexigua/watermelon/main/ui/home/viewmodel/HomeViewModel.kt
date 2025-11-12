package com.gamexigua.watermelon.main.ui.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.TimeUtils
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.HomeRepository
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.core.model.config.UpdateInfo
import com.gamexigua.watermelon.core.model.game.AppUpgrade
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.main.ui.dialog.PrivacyAuthorizationDialog
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import dagger.hilt.android.lifecycle.HiltViewModel
import jonathanfinerty.once.Once
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

//    private val _spareadLiveData = MutableLiveData<List<SpareadList.Sparead>>()
//    val spareadLiveData: LiveData<List<SpareadList.Sparead>>
//        get() = _spareadLiveData

    private val _floatBallAd = MutableLiveData<PayEntranceAppBean>()
    val floatBallAd: LiveData<PayEntranceAppBean>
        get() = _floatBallAd

    private val _homeDialogAction = MutableStateFlow("")
    val homeDialogAction: StateFlow<String> = _homeDialogAction

    var updateInfo: AppUpgrade? = null
    var firstPayEntrance: PayEntranceAppBean? = null

    init {
//        getSpareadList()
        getUserInfo()
    }

    private fun getUserInfo() {
        Logger.e("HomeViewModel:getAppInfo")
        viewModelScope.launch {
            userRepository.getAppInfo(onError = { errorInfo ->
                Toaster.show(errorInfo)
            }).collect {

            }
        }
        val token = TokenManager.getToken()
        if (!token.isNullOrEmpty()) {
            viewModelScope.launch {
                userRepository.getUserInfo(token) { errorInfo ->
                }.collect { userInfo ->
                    UserManager.saveUserInfo(userInfo)

                    // 获取悬浮球数据
//                    getFloatBallAd()

                    getHomeDialogAction()
                }
            }
        }
    }

    /**
     * 获取云游戏列表
     */
//    private fun getSpareadList() {
//        viewModelScope.launch {
//            homeRepository.getSpareadList(
//                onError = {
//                    Logger.e("getSpareadList error: $it")
//                }
//            ).collect { result ->
//                _spareadLiveData.value = result.toMutableList()
//            }
//        }
//    }

    /**
     * 获取app版本更新
     */
    fun getAppUpdate(): Flow<AppUpgrade> {
        return userRepository.getAppUpdate(AppUtils.getAppVersionName())
    }

    /**
     * 获取悬浮球广告位
     */
    private fun getFloatBallAd() {
        viewModelScope.launch {
            userRepository.getFloatBallAd().collect {
                _floatBallAd.value = it
            }
        }
    }

    /**
     * 获取首页排队数据的队列
     */
    private fun getHomeDialogAction() {
        viewModelScope.launch {
            // 检查更新
            getAppUpdate().collect { appUpgrade ->
                this@HomeViewModel.updateInfo = appUpgrade
                _homeDialogAction.emit(DialogAction.ACTION_APP_UPDATE)
            }.runCatching {
                Logger.i("无需版本更新")
            }

            // 检查首充套餐是否支付成功
//            homeRepository.checkHomeProduct().collect { data ->
//                if (data != null) {
//                    this@HomeViewModel.firstPayEntrance = data
//                    _homeDialogAction.emit(DialogAction.ACTION_FIRST_PAY)
//                }
//            }

            val userInfo = UserManager.getUserInfo()
            if (userInfo != null) {
//            if (userInfo != null && userInfo.idCardClient.isEmpty()) {

                /**
                 * 当前弹窗一天只允许显示一次
                 */
                val lastShownDate = MMKV.defaultMMKV().decodeString(MMKVTag.HOME_AUTH_DIALOG_SHOW)
                val currentDate = TimeUtils.getNowString(TimeUtils.getSafeDateFormat("yyyy-MM-dd"))
                if (currentDate != lastShownDate) {
                    if (!userInfo.idCard.isNullOrEmpty())
                        _homeDialogAction.emit(DialogAction.ACTION_AUTHENTICATION)
//                    userRepository.checkUserAuthentication().collect { preventIndulgeInfo ->
//                        // 开启了实名认证
//                        if (preventIndulgeInfo.status != 2 && preventIndulgeInfo.indulgeType != 4) {
//                            _homeDialogAction.emit(DialogAction.ACTION_AUTHENTICATION)
//                        }
//                    }
                }
            }

            _homeDialogAction.emit(DialogAction.ACTION_FINISH)
        }
    }

    /**
     * 判断是否需要显示隐私协议弹窗
     */
    fun getPrivacyStatus(): Boolean {
        val thisAppSession =
            Once.beenDone(Once.THIS_APP_SESSION, PrivacyAuthorizationDialog.SHOW_NEW_SESSION_DIALOG)
        val privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
        return !privacyStatus && !thisAppSession
    }
}

/**
 *
 */
object DialogAction {
    // 隐私协议弹窗
    const val ACTION_PRIVACY = "privacy"

    // app 更新
    const val ACTION_APP_UPDATE = "app_update"

    // 首充套餐
    const val ACTION_FIRST_PAY = "first_pay"

    // 用户实名认证
    const val ACTION_AUTHENTICATION = "first_authentication"

    // 所有弹窗都已经请求完毕
    const val ACTION_FINISH = "action_finish"
}