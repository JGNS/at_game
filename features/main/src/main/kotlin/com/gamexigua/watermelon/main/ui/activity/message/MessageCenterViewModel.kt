package com.gamexigua.watermelon.main.ui.activity.message

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.user.SystemMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class MessageCenterViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    fun getMessageNotifyListData(): Flow<List<SystemMessage>> {
        return userRepository.getMessageNotifyListData()
    }
}