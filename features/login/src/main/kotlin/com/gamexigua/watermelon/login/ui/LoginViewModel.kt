package com.gamexigua.watermelon.login.ui

import android.R.attr.data
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.channel.LoginMethod
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.LoginRepository
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.BaseResultV1
import com.gamexigua.watermelon.core.model.login.Login
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.orhanobut.logger.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _verificationCodeState = MutableLiveData<String>()
    val verificationCodeState: LiveData<String>
        get() = _verificationCodeState

    private val _loginState = MutableLiveData<String>()
    val loginState: LiveData<String>
        get() = _loginState

    /**
     * 获取手机验证码
     */
    fun getVerificationCode(phone: String) {
        viewModelScope.launch {
            //内部flow，指定ioDispatcher
            loginRepository.getVerificationCode(phone, onError = {
                _verificationCodeState.postValue(it)
            }).collect { result ->
                // 验证码发送成功
                _verificationCodeState.value = result.message
            }
        }
    }

    /**
     * 获取手机验证码
     */
    fun getVerificationCode2(phone: String, onError: (String?) -> Unit): Flow<BaseResultV1<Any?>> {
        return loginRepository.getVerificationCode(phone, onError)
    }

    /**
     * 登录
     */
    fun loginByCode(phone: String, code: String, inviteCode: String) {
        viewModelScope.launch {
//            val channel = Channel.getDefault().channel
//            val imei = Channel.getDefault().channel
//            val loginKind = AppConstant.LOGIN_KIND
//            loginRepository.loginByCode(phone, code, channel, imei, loginKind, onError = {
//                _loginState.postValue(it)
//            }).collect { loginData ->
//                loginSuccess(loginData)
//            }
            loginRepository.loginByCodeNew(phone, code, inviteCode, onError = {
                _loginState.postValue(it)
            }).collect { loginData -> loginSuccess(loginData) }
        }
    }

//    private fun getUserInfo(loginInfo: Login) {
//        viewModelScope.launch {
//            userRepository.getUserInfo(loginInfo.token, onError = {
//                _loginState.postValue(it)
//            }).collect { userInfo ->
//                saveLoginInfo(loginInfo.token, userInfo)
//                // 登录成功，回到app主页
//                _loginState.value = SUCCESS
//            }
//        }
//    }

    private fun saveLoginInfo(loginData: LoginResponse) {

        TokenManager.saveToken(loginData.accessToken)
        TokenManager.saveRefreshToken(loginData.refreshToken)
        TokenManager.saveExpiresIn(loginData.expiresIn)
        UserManager.saveUserInfo(loginData.user)
//        UserManager.saveLoginInfo(loginData)
    }

//    fun setOneKeyLoginStatus(oneKeyLoginToken: String) {
//        viewModelScope.launch {
//            loginRepository.oneKeyLogin(oneKeyLoginToken, onError = {
//                _verificationCodeState.postValue(it)
//            }).collect { loginData ->
//                loginSuccess(loginData)
//            }
//        }
//    }

    fun wxLogin(wxResultCode: String, inviteCode: String, onError: (Int, String) -> Unit) {
        viewModelScope.launch {
            loginRepository.wxLogin(wxResultCode, inviteCode, onError = { errorInfo ->
                onError(-11100, errorInfo)
            }).collect { result ->
//                val loginData = result.data
//                if (result.code == 0 && loginData != null) {
//                    loginSuccess(loginData)
//                } else {
//                    onError(result.code, result.message)
//                }
                var loginResponse = result.data
                if (result.code == 200 && loginResponse != null) {
                    loginSuccess(loginResponse)
                } else {
                    onError(result.code, result.message)
                }
            }
        }
    }

//    fun wxLogin(openId: String, unionId: String, onError: (Int, String) -> Unit) {
//        viewModelScope.launch {
//            loginRepository.wxLogin(openId, unionId, onError = { errorInfo ->
//                onError(-11100, errorInfo)
//            }).collect { result ->
//                val loginData = result.data
//                if (result.code == 0 && loginData != null) {
//                    loginSuccess(loginData)
//                } else {
//                    onError(result.code, result.message)
//                }
//            }
//        }
//    }

//    fun qqLogin(qqOpenid: String, onError: (Int, String) -> Unit) {
//        viewModelScope.launch {
//            loginRepository.qqLogin(qqOpenid, onError = { errorInfo ->
//                onError(-11100, errorInfo)
//            }).collect { result ->
//                val loginData = result.data
//                if (result.code == 0 && loginData != null) {
//                    loginSuccess(loginData)
//                } else {
//                    onError(result.code, result.message)
//                }
//            }
//        }
//    }

    fun bindPhone(phone: String, code: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            loginRepository.wxBind(phone, code, onError = { errorInfo ->
                onError(errorInfo)
            }).collect {
                if (it.code == 200) {
                    viewModelScope.launch(Dispatchers.Main) {
                        _loginState.value = SUCCESS
                    }
                    Logger.i("WX 绑定成功")
                } else {
                    onError(it.message)
                }
            }
        }
    }

    fun bindPhoneWithCode(
        phone: String,
        code: String,
        wxOpenId: String,
        wxUnionId: String,
        qqOpenId: String,
        onError: (String) -> Unit
    ) {
//        viewModelScope.launch {
//            loginRepository.bindPhoneWithCode(phone, code, wxOpenId, wxUnionId, qqOpenId, onError)
//                .collect { result ->
//                    val loginData = result.data
//                    if (result.code == 0 && loginData != null) {
//                        loginSuccess(loginData)
//                    } else if (result.code == -1) {
//                        onError(result.message)
//                    } else {
//                        onError(result.message)
//                    }
//                }
//        }
    }

//    /**
//     * 登录，使用闪验本机校验 api
//     */
//    fun loginPhoneWithOneKeyLoginToken(
//        phone: String,
//        oneKeyLoginToken: String,
//        wxOpenId: String = "",
//        wxUnionId: String = "",
//        qqOpenId: String = ""
//    ) {
//        viewModelScope.launch {
//            loginRepository.loginPhoneWithOneKeyLoginToken(phone, wxOpenId, wxUnionId, qqOpenId, oneKeyLoginToken, onError = {
//                getVerificationCode(phone)
//            }).collect { result ->
//                val loginData = result.data
//                if (result.code == 0 && loginData != null) {
//                    loginSuccess(loginData)
//                } else {
//                    getVerificationCode(phone)
//                }
//            }
//        }
//    }

    //    private suspend fun loginSuccess(loginData: Login) = withContext(Dispatchers.Default) {
//        Channel.getDefault().activation(loginData.token)
//        // 登录成功
//        if (loginData.firstLogin.toInt() == 1) {
//            Channel.getDefault().register(LoginMethod.PHONE, loginData.token)
//        }
//        Channel.getDefault().login(LoginMethod.PHONE)
//        getUserInfo(loginData)
//    }
    private suspend fun loginSuccess(loginData: LoginResponse) = withContext(Dispatchers.Default) {
//        Channel.getDefault().activation(loginData.token)
        // 登录成功
//        if (loginData.firstLogin.toInt() == 1) {
//            Channel.getDefault().register(LoginMethod.PHONE, loginData.token)
//        }
//        Channel.getDefault().login(LoginMethod.PHONE)
//        getUserInfo(loginData)
        Logger.i("WX 登录成功: ${loginData}")
        saveLoginInfo(loginData)
        loginData.user?.phone?.isEmpty()?.let { hasBindPhone = !it }
        // 登录成功，回到app主页
        viewModelScope.launch(Dispatchers.Main) {
            _loginState.value = SUCCESS
        }
    }

    var hasBindPhone = false

    companion object {
        const val SUCCESS = "Success"
        const val OK = "ok"
    }
}