package com.gamexigua.watermelon.core.data.repository

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.model.config.QQGroupConfig
import com.gamexigua.watermelon.core.model.config.UpdateInfo
import com.gamexigua.watermelon.core.model.game.AppUpgrade
import com.gamexigua.watermelon.core.model.login.AppInfo
import com.gamexigua.watermelon.core.model.login.UserInfo
import com.gamexigua.watermelon.core.model.pay.PayDto
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.core.model.pay.PayOrderInfo
import com.gamexigua.watermelon.core.model.user.ContactResponse
import com.gamexigua.watermelon.core.model.user.PreventIndulgeInfo
import com.gamexigua.watermelon.core.model.user.SystemMessage
//import com.gamexigua.watermelon.core.model.user.UserInfo
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

interface UserRepository {
    @WorkerThread
    fun getAppService(
        token: String,
        onError: (String?) -> Unit
    ): Flow<ContactResponse>

    @WorkerThread
    fun getAppInfo(
        onError: (String?) -> Unit
    ): Flow<AppInfo>

    @WorkerThread
    fun getUserInfo(
        token: String,
        onError: (String?) -> Unit
    ): Flow<UserInfo>

//    suspend fun getUseDetail(token: String): UserInfo?

    @WorkerThread
    fun redeemCode(
        redemptionCode: String,
        onError: (String?) -> Unit
    ): Flow<String>

    @WorkerThread
//    fun getAppList(): Flow<UpdateInfo>
    fun getAppUpdate(version: String): Flow<AppUpgrade>

    @WorkerThread
    fun queryOrderState(
        orderNumber: String, onError: (String?) -> Unit
    ): Flow<PayOrderInfo>

    @WorkerThread
    fun getMessageNotifyListData(): Flow<List<SystemMessage>>

    @WorkerThread
    fun checkCancellationState(onError: (String?) -> Unit): Flow<Boolean>

    @WorkerThread
    fun cancellationSubmit(): Flow<Boolean>

    @WorkerThread
    fun cancellationCancel(): Flow<Boolean>

//    @WorkerThread
//    fun authenticationInfo(name: String, idCard: String, onError: (String?) -> Unit): Flow<Boolean>

    @WorkerThread
    fun getPayEntranceApp(payEntrancePosition: Int): Flow<PayEntranceAppBean>

    @WorkerThread
//    fun checkUserAuthentication(onFailure: (String?) -> Unit = {}): Flow<PreventIndulgeInfo>
    fun checkUserAuthentication(
        realName: String,
        idCard: String,
        onFailure: (String?) -> Unit = {}
    ): Flow<Any?>

    @WorkerThread
    fun everyDaySign(operate: Int): Flow<Int>

    @WorkerThread
    fun getQQGroupInfo(): Flow<QQGroupConfig>

    @WorkerThread
    fun appPay(paramsInfo: JSONObject, onError: (String) -> Unit): Flow<PayDto>

    @WorkerThread
    suspend fun listChargeOrder(positionId: Int): Int

    @WorkerThread
    fun getFloatBallAd(): Flow<PayEntranceAppBean>

    suspend fun getPayEntranceOrderStatus(positionId: Int): Boolean
}