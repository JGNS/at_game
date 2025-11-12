package com.gamexigua.watermelon.core.data.repository.control

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.model.config.UseDetailData
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import com.gamexigua.watermelon.core.model.game.KeyboardInfo
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

interface RemoteRepository {
    @WorkerThread
    fun getUserDetail(): Flow<UseDetailData>
    fun getUserInfo(token: String, onError: (String?) -> Unit): Flow<UserInfo>

    @WorkerThread
    fun checkUserExistsWhite(): Flow<Boolean>

    fun loginOut():Flow<Any?>

    @WorkerThread
    fun getKeyboardCategoryList(): Flow<List<KeyboardCategory>>

    @WorkerThread
    fun getKeyboardByCategoryId(categoryId: Int): Flow<List<KeyboardInfo>>

    @WorkerThread
    fun uploadKeyboard(categoryId: Int, keyboardConfig: String, keyboardName: String): Flow<Boolean>

    @WorkerThread
    fun getTimestamp(): Flow<String>

    @WorkerThread
    fun getUserChargebackTime(): Flow<JSONObject>
}