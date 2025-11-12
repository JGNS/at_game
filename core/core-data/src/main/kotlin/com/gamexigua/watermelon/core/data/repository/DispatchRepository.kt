package com.gamexigua.watermelon.core.data.repository

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.dispatch.Dispatch
import com.gamexigua.watermelon.core.model.game.ArchivesData
import kotlinx.coroutines.flow.Flow

interface DispatchRepository {

    @WorkerThread
    fun getDispatchList(
        onError: (String?) -> Unit
    ): Flow<Dispatch>

    suspend fun connectDispatch(currentCloudGame: Game, dispatch: Dispatch, archivesData: ArchivesData?)

    fun sendMessage(dispatchMessage: String)

    fun checkDisPatchConnect(): Boolean
}