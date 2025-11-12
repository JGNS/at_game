package com.gamexigua.watermelon.main.ui.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.data.repository.HomeRepository
import com.gamexigua.watermelon.core.model.game.BannerBean
import com.gamexigua.watermelon.core.model.game.GameItem
import com.gamexigua.watermelon.core.model.game.HotGameBean
import com.gamexigua.watermelon.core.model.game.HotGames
import com.orhanobut.logger.Logger
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class HomeGameViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
//    @Assisted("spareadId") private val spareadId: Int,
//    @Assisted("position") private val position: Int
) : ViewModel() {

//    private val _homeEntitysLiveData = MutableLiveData<List<HomeEntity>>()
//    val homeEntitysLiveData: LiveData<List<HomeEntity>>
//        get() = _homeEntitysLiveData
    private val _banner = MutableLiveData<List<BannerBean>>()
    val banner: LiveData<List<BannerBean>> get() = _banner

    private val _hotGames = MutableLiveData<List<HotGameBean>>()

    val gotGames: LiveData<List<HotGameBean>> get() = _hotGames

    private val _moreGames = MutableLiveData<List<HotGameBean>>()

    val moreGames: LiveData<List<HotGameBean>> get() = _moreGames

    private val _newGames = MutableLiveData<List<GameItem>>()

    val newGames: LiveData<List<GameItem>> get() = _newGames

    init {
//        fetchHomeCloudGameList()
        getBanner()
        getGames()
    }

    private fun getGames() {
        viewModelScope.launch {
            homeRepository.getMore(onError = {
                Logger.e("_hotGames error: $it")
            })
                .collect { result ->
//                    Logger.e("_hotGames success result, result=$result")
                    //[Sparead(id=30, name=推荐, index=2), Sparead(id=29, name=游戏库, index=1)]
                    _moreGames.value = result
                }
        }
        viewModelScope.launch {
            homeRepository.getHot(onError = {
                Logger.e("_hotGames error: $it")
            })
                .collect { result ->
//                    Logger.e("_hotGames success result, result=$result")
                    //[Sparead(id=30, name=推荐, index=2), Sparead(id=29, name=游戏库, index=1)]
                    _hotGames.value = result
                }
        }
        viewModelScope.launch {
            homeRepository.getNew(onError = {
                Logger.e("getNew error: $it")
            })
                .collect { result ->
//                    Logger.e("getNew success result, result=$result")
                    //[Sparead(id=30, name=推荐, index=2), Sparead(id=29, name=游戏库, index=1)]
                    _newGames.value = result
                }
        }
    }

    private fun getBanner() {
        viewModelScope.launch {
            homeRepository.getBanner(onError = {
                Logger.e("getBanner error: $it")
            })
                .collect { result ->
//                    Logger.e("getBanner success result, result=$result")
                    //[Sparead(id=30, name=推荐, index=2), Sparead(id=29, name=游戏库, index=1)]
                    _banner.value = result
                }
        }
    }

    /**
     * 获取云游戏列表
     */
//    private fun fetchHomeCloudGameList() {
//        viewModelScope.launch {
//            homeRepository.fetchHomeList(
//                spareadId = spareadId,
//                position = position,
//                onError = {
//                    Logger.i("fetchHomeCloudGameList onError: ${it}")
//                }
//            ).collect { result ->
//                _homeEntitysLiveData.value = result.toMutableList()
//            }
//        }
//    }

//    @dagger.assisted.AssistedFactory
//    interface AssistedFactory {
//        fun create(
////            @Assisted("spareadId") spareadId: Int,
////            @Assisted("position") position: Int
//        ): HomeGameViewModel
//    }
//
//    companion object {
//        fun provideFactory(
//            assistedFactory: AssistedFactory,
////            spareadId: Int,
////            position: Int,
//        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
//            @Suppress("UNCHECKED_CAST")
//            override fun <T : ViewModel> create(modelClass: Class<T>): T {
//                return assistedFactory.create() as T
//            }
//        }
//    }
}