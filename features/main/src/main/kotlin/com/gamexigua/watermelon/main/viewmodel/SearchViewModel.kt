package com.gamexigua.watermelon.main.viewmodel

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.core.data.repository.GameDetailRepository
import com.gamexigua.watermelon.core.model.game.GameInfo
import com.gamexigua.watermelon.core.model.game.PlayTopGame
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val gameDetailRepository: GameDetailRepository
) : ViewModel() {

    private var searchPage = 0
    var searchText = ""

    fun getPlayTop(): Flow<List<PlayTopGame>> {
        return gameDetailRepository.getPlayTop()
    }

    fun searchGame(
        type: String = "",
        keyword: String,
        pageCount: Int = 0,
        onError: (String) -> Unit
    ): Flow<List<GameInfo>> {
        this.searchText = keyword
        this.searchPage = pageCount
        return gameDetailRepository.searchGame(type, searchText, searchPage, onError)
    }

    /**
     * 加载第二页或者更多的搜索结果
     */
    fun loadMoreSearchGame(onError: (String) -> Unit): Flow<List<GameInfo>> {
        searchPage++
        return gameDetailRepository.searchGame("", searchText, searchPage, onError)

    }
}