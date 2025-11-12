package com.gamexigua.watermelon.core.data.repository.main

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.model.game.GameRecord
import com.gamexigua.watermelon.core.model.game.GameRecordResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
import com.gamexigua.watermelon.core.model.user.UserRecentlyGame
import kotlinx.coroutines.flow.Flow

interface MineRepository {

    @WorkerThread
    fun getGameOftenList(onError: (String) -> Unit = {}): Flow<List<GameRecord>>

    @WorkerThread
    fun getUserInfo(
        token: String,
        onError: (String?) -> Unit
    ): Flow<UserInfo>
}