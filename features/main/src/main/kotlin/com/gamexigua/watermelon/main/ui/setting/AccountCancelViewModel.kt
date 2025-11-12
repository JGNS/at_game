package com.gamexigua.watermelon.main.ui.setting

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepository
import com.gamexigua.watermelon.core.model.login.LoginResponse
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class AccountCancelViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val remoteRepository: RemoteRepository,
) : ViewModel() {

    /**
     * 查询用户注销状态
     */
    fun checkCancellationState(onError: (String?) -> Unit): Flow<Boolean> {
        return userRepository.checkCancellationState(onError)
    }

    /**
     * 确认注销账号
     */
    fun cancellationSubmit(): Flow<Boolean> {
        return userRepository.cancellationSubmit()
    }

    /**
     * 撤回账号注销申请
     */
    fun cancellationCancel(): Flow<Boolean> {
        return userRepository.cancellationCancel()
    }

    fun checkUserExistsWhite(): Flow<Boolean> {
        return remoteRepository.checkUserExistsWhite()
    }

    fun loginOut(): Flow<Any?> {
        return remoteRepository.loginOut()
    }
}