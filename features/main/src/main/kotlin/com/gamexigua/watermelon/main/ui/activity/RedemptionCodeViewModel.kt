package com.gamexigua.watermelon.main.ui.activity

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class RedemptionCodeViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    fun redeemCode(redemptionCode: String, onError: (String?) -> Unit): Flow<String> {
        return userRepository.redeemCode(redemptionCode, onError)
    }
}