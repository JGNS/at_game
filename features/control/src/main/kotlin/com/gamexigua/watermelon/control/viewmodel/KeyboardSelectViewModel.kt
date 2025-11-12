package com.gamexigua.watermelon.control.viewmodel

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepository
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import com.gamexigua.watermelon.core.model.game.KeyboardInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class KeyboardSelectViewModel @Inject constructor(
    private val remoteRepository: RemoteRepository,
) : ViewModel() {

    fun getKeyboardCategoryList(): Flow<List<KeyboardCategory>> {
        return remoteRepository.getKeyboardCategoryList()
    }

    fun getKeyboardByCategoryId(categoryId: Int): Flow<List<KeyboardInfo>> {
        return remoteRepository.getKeyboardByCategoryId(categoryId)
    }

}