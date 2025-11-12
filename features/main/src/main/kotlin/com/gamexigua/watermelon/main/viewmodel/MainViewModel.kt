package com.gamexigua.watermelon.main.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.data.repository.HomeRepository
import com.gamexigua.watermelon.core.model.config.MineRedBadgeStatus
import com.orhanobut.logger.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    // 获取 "我的" 小红点状态
//    fun getMineResBadgeStatus(mineResBadgeStatus: (status: MineRedBadgeStatus) -> Unit) {
//        viewModelScope.launch {
//            homeRepository.mineRedBadgeStatus().collect { mineResBadgeStatus ->
//                mineResBadgeStatus(mineResBadgeStatus)
//            }
//        }
//    }
}