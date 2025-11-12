package com.gamexigua.watermelon.core.data.repository.main

import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
//import com.gamexigua.watermelon.core.model.user.UserKind
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class MineRepositoryIml @Inject constructor(
    private val client: LePlayClient,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : MineRepository {

    override fun getGameOftenList(onError: (String) -> Unit) = flow {
        client.getGameOftenList(TokenManager.getToken()!!)
            .suspendOnSuccess {
                val resultCode = data.code
                if (resultCode == 200) {
                    emit(data.data?.list ?: emptyList())
                }
            }
    }.flowOn(ioDispatcher).catch { e ->
        emit(emptyList()) // 可选：发出空数据，防止崩溃
    }

    override fun getUserInfo(token: String, onError: (String?) -> Unit) = flow {
        val userInfo = client.userInfo(token)
        userInfo.suspendOnSuccess {
            if (data.code == 200 && data.data != null) {
                UserManager.saveUserInfo(data.data)
//                getChannelInfo(data.data!!.channel)
                emit(data.data!!)
            } else {
                onError(data.message)
            }
        }.onFailure {
            onError(message())
        }
    }.flowOn(ioDispatcher)
}
