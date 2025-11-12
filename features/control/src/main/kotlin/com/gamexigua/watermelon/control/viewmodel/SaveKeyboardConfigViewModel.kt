package com.gamexigua.watermelon.control.viewmodel

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepository
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class SaveKeyboardConfigViewModel @Inject constructor(
    private val remoteRepository: RemoteRepository,
) : ViewModel() {

    fun checkUserExistsWhite(): Flow<Boolean> {
        return remoteRepository.checkUserExistsWhite()
    }

    fun getKeyboardCategoryList(): Flow<List<KeyboardCategory>> {
        return remoteRepository.getKeyboardCategoryList()
    }

    fun uploadKeyboard(categoryId: Int, keyboardConfig: String, keyboardName: String): Flow<Boolean> {
        return remoteRepository.uploadKeyboard(categoryId, keyboardConfig, keyboardName)
    }
}