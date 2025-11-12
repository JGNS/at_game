package com.gamexigua.watermelon.core.data.repository

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.core.model.config.MineRedBadgeStatus
import com.gamexigua.watermelon.core.model.game.BannerBean
import com.gamexigua.watermelon.core.model.game.GameItem
import com.gamexigua.watermelon.core.model.game.HotGameBean
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
//import com.gamexigua.watermelon.core.model.user.UserInfo
import kotlinx.coroutines.flow.Flow

interface HomeRepository {

    @WorkerThread
//    fun getSpareadList(
//        onError: (String?) -> Unit
//    ): Flow<List<SpareadList.Sparead>>

//    @WorkerThread
//    fun fetchHomeList(
//        spareadId: Int,
//        position: Int,
//        onError: (String?) -> Unit
//    ): Flow<List<HomeEntity>>

//    @WorkerThread
//    fun mineRedBadgeStatus(): Flow<MineRedBadgeStatus>

//    suspend fun getPayEntranceApp(payEntrancePosition: Int): PayEntranceAppBean?
//
//    @WorkerThread
//    fun checkHomeProduct(): Flow<PayEntranceAppBean?>

    fun getBanner(onError: (String?) -> Unit): Flow<List<BannerBean>>
    fun getHot(onError: (String?) -> Unit): Flow<List<HotGameBean>>
    fun getMore(onError: (String?) -> Unit): Flow<List<HotGameBean>>
    fun getNew(onError: (String?) -> Unit): Flow<List<GameItem>>

}