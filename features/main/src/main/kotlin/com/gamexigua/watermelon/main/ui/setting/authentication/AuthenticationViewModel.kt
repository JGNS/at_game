package com.gamexigua.watermelon.main.ui.setting.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.LoginRepository
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.BaseResultV1
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val loginRepository: LoginRepository,
) : ViewModel() {

    /**
     * 实名认证
     */
    fun checkAuthentication(name: String, idCard: String, onError: (String?) -> Unit): Flow<Any?> {
        return userRepository.checkUserAuthentication(name, idCard, onError)
    }

    /**
     * 获取手机验证码
     */
    fun getVerificationCode(phone: String, onError: (String?) -> Unit): Flow<BaseResultV1<Any?>> {
        return loginRepository.getVerificationCode(phone, onError)
    }

    fun checkSmsCode(phone: String, smsCode: String, onError: (String?) -> Unit): Flow<Boolean> {
        return loginRepository.checkSmsCode(phone, smsCode, onError)
    }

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
}