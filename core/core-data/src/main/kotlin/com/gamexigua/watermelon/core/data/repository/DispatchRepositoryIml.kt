package com.gamexigua.watermelon.core.data.repository

import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.common.dispatch.DispatchBusiness
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.data.websocket.dispatch.DisPatchCenterManage
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.database.entity.AnTongExtra
import com.gamexigua.watermelon.core.database.entity.CurrentConnectConfigEntity
import com.gamexigua.watermelon.core.database.entity.HmcpExtra
import com.gamexigua.watermelon.core.database.entity.asEntity
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.dispatch.Dispatch
import com.gamexigua.watermelon.core.model.game.ArchivesData
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

class DispatchRepositoryIml @Inject constructor(
    private val client: LePlayClient,
    private val currentConnectConfigDao: CurrentConnectConfigDao,
    private val disPatchCenterManage: DisPatchCenterManage,
    @Dispatcher(LePlayAppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) : DispatchRepository {

    override fun getDispatchList(onError: (String?) -> Unit) = flow {
        val requestBody = JSONObject().apply {
            put("index", 1)
            put("num", 1)
            put("status", 1)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())

        val response = client.dispatchList(requestBody)

        response.suspendOnSuccess {
            val dispatch = data.data?.list?.firstOrNull()
            if (dispatch != null) {
                val dispatchEntity = dispatch.asEntity()
                val currentConnectConfigEntity = CurrentConnectConfigEntity()
                currentConnectConfigEntity.dispatchEntity = dispatchEntity
                emit(dispatch)
            } else {
                onError("not fond dispatch")
            }
        }.onFailure {
            onError(message())
        }

    }.flowOn(ioDispatcher)

    override suspend fun connectDispatch(currentCloudGame: Game, dispatch: Dispatch, archivesData: ArchivesData?) =
        withContext(ioDispatcher) {
            insertCurrentConnectConfig(currentCloudGame, dispatch, archivesData)
            // 发起链接
            disPatchCenterManage.connectDispatch()
        }

    private suspend fun insertCurrentConnectConfig(currentCloudGame: Game, dispatch: Dispatch, archivesData: ArchivesData?) =
        withContext(ioDispatcher) {
            val dispatchEntity = dispatch.asEntity()

            val configEntity = CurrentConnectConfigEntity().apply {
                this.gameId = currentCloudGame.ID ?: 0
                this.isReconnect = false
                this.dispatchEntity = dispatchEntity
                this.platformType = PlatformType.DIS_PATCH_CENTER
                this.business = DispatchBusiness.CLOUD_GAME

                // 当 target 为空的时候，默认设置海马，防止进不去游戏
                this.target = archivesData?.target ?: HmcpSdk.TARGET
                // 将存档数据传入
                val archives = archivesData?.list?.firstOrNull()
                if (archives != null) {
                    this.archives = archives
                }
            }

            // 添加海马云游戏启动路径
            val hmcpPackageName = currentCloudGame.gamePath
            if (!hmcpPackageName.isNullOrEmpty()) {
                val hmcpExtra = HmcpExtra()
                hmcpExtra.packageName = hmcpPackageName
                configEntity.hmcpExtra = hmcpExtra
            }

            val anTongSwitch = currentCloudGame.anTongSwitch
            if (anTongSwitch == 1) {
                val anTongExtra = AnTongExtra()
                anTongExtra.packageName = currentCloudGame.anTongGameID
                anTongExtra.param = currentCloudGame.anTongParam
                configEntity.anTongExtra = anTongExtra
            }

            currentConnectConfigDao.insertCurrentConnectConfig(configEntity)
        }


    override fun sendMessage(dispatchMessage: String) {
        disPatchCenterManage.sendMessage(dispatchMessage)
    }

    override fun checkDisPatchConnect(): Boolean {
        return disPatchCenterManage.checkDisPatchConnect()
    }
}