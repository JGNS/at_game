package com.gamexigua.watermelon.core.data.repository

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.dispatch.CloudGameReconnectState
import com.gamexigua.watermelon.core.model.dispatch.LogoutRemoteBean
import com.gamexigua.watermelon.core.model.game.Archive
import com.gamexigua.watermelon.core.model.game.ArchiveResResp
import com.gamexigua.watermelon.core.model.game.ArchivesData
import com.gamexigua.watermelon.core.model.game.ArchivesResult
import com.gamexigua.watermelon.core.model.game.ConfigResp
import com.gamexigua.watermelon.core.model.game.GameBean
import com.gamexigua.watermelon.core.model.game.GameInfo
import com.gamexigua.watermelon.core.model.game.GameSignBean
import com.gamexigua.watermelon.core.model.game.GameType
import com.gamexigua.watermelon.core.model.game.LastPlay
import com.gamexigua.watermelon.core.model.game.PlayTopGame
import kotlinx.coroutines.flow.Flow

interface GameDetailRepository {
    fun getUserLast(onError: (String?) -> Unit): Flow<LastPlay>
    fun getGameSign(gameId: String, onError: (String?) -> Unit): Flow<GameSignBean>
    fun getConfig(onError: (String?) -> Unit): Flow<ConfigResp>
    fun getArchive(gameId: String, onError: (String?) -> Unit): Flow<List<Archive>>

    @WorkerThread
    fun getGameByGameId(
        gameId: String,
        onError: (String?) -> Unit
    ): Flow<GameBean>

//    suspend fun getCloudGameIsReconnect(): CloudGameReconnectState?

    @WorkerThread
    fun getCloudGameIsReconnect(onError: (String?) -> Unit): Flow<CloudGameReconnectState>

    suspend fun reconnectDevice(currentCloudGame: Game, onError: (String) -> Unit)

    suspend fun reconnectHistoryDevice(onError: (String) -> Unit)

    @WorkerThread
    suspend fun logoutDevice(onError: (Int) -> Unit): Flow<LogoutRemoteBean>

    @WorkerThread
    suspend fun getKeyboardById(keyBoardId: Int, onError: (String) -> Unit): Flow<String>

    @WorkerThread
    fun getPlayTop(): Flow<List<PlayTopGame>>

    @WorkerThread
    fun searchGame(
        type: String,
        keyword: String,
        pageCount: Int,
        onError: (String) -> Unit
    ): Flow<List<GameInfo>>

    @WorkerThread
    fun getGameType(onError: (String) -> Unit): Flow<List<String>>

    @WorkerThread
    fun searchGameForType(
        type: String,
        keyword: String,
        pageCount: Int,
        onError: (String) -> Unit
    ): Flow<List<GameInfo>>

    @WorkerThread
    fun getProductByGameId(gameId: Int): Flow<Boolean>

    @WorkerThread
    suspend fun addOftenGame()

    @WorkerThread
    suspend fun requestHmcpAnTongConfig(gameId: Int): ArchivesData?
}