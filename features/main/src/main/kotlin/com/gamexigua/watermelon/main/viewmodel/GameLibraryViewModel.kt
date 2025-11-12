package com.gamexigua.watermelon.main.viewmodel

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.GameDetailRepository
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.game.GameInfo
import com.gamexigua.watermelon.core.model.game.GameType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class GameLibraryViewModel @Inject constructor(
    private val gameDetailRepository: GameDetailRepository
) : ViewModel() {

    private var pageCount = 0
    private var type = ""
    private var keyword = ""

    fun getGameTypes(onError: (String) -> Unit): Flow<List<String>> {
        return gameDetailRepository.getGameType(onError)
    }

    fun searchGameForType(
        type: String,
        keyword: String,
        onError: (String) -> Unit
    ): Flow<List<GameInfo>> {
        val pageCount = 0
        this.type = type
        this.keyword = keyword
        return gameDetailRepository.searchGameForType(type,keyword, pageCount, onError)
    }

    /**
     * 加载第二页或者更多
     */
    fun loadMoreSearchGame(retryPageCount: Int = -1, onError: (String) -> Unit): Flow<List<GameInfo>> {
        if (retryPageCount != -1) {
            this.pageCount = retryPageCount
        } else {
            this.pageCount++
        }

        return gameDetailRepository.searchGameForType(type, this.keyword,this.pageCount, onError)
    }

    /**
     * 获取重试后的
     */
    fun getRetryPageCount(): Int {
        return pageCount
    }
}