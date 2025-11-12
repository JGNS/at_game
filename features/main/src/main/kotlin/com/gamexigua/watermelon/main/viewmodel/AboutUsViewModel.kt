package com.gamexigua.watermelon.main.viewmodel

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.user.ContactResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class AboutUsViewModel @Inject constructor(private val userRepository: UserRepository) :
    ViewModel() {

    fun checkService(onError: (String?) -> Unit): Flow<ContactResponse> {
        var token = TokenManager.getToken()
        return userRepository.getAppService(token!!, onError)
    }

}