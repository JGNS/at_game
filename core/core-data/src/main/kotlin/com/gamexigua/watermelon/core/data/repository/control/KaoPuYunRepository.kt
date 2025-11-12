package com.gamexigua.watermelon.core.data.repository.control

import kotlinx.coroutines.flow.Flow

interface KaoPuYunRepository {

    fun getKaoPuChannelID(): String

    fun getKaoPuToken(): String

    fun isReconnect(): Boolean

    fun getKaoPuSession(): String

    fun getCurrentGameId(): Int

    fun changeResolutionOrFps(level: Int)

    fun getCustomKeyboardPath(): String

    fun getKaoPuYunChannelID(onError: (String) -> Unit): Flow<String>

    fun leaveTemporarily(time: Int)
}