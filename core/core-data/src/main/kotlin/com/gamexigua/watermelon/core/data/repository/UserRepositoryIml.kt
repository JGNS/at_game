package com.gamexigua.watermelon.core.data.repository

import com.blankj.utilcode.util.AppUtils
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.constant.NetworkConstant
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.model.config.QQGroupConfig
import com.gamexigua.watermelon.core.model.game.AppUpgrade
import com.gamexigua.watermelon.core.model.login.AppInfo
import com.gamexigua.watermelon.core.model.login.UserInfo
import com.gamexigua.watermelon.core.model.pay.PayDto
import com.gamexigua.watermelon.core.model.pay.PayOrderInfo
import com.gamexigua.watermelon.core.model.user.ContactResponse
import com.gamexigua.watermelon.core.model.user.PreventIndulgeInfo
import com.gamexigua.watermelon.core.model.user.SystemMessage
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.toRequestBody
import com.orhanobut.logger.Logger
import com.skydoves.sandwich.getOrNull
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

class UserRepositoryIml @Inject constructor(
    private val client: LePlayClient,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : UserRepository {

    override fun getAppService(token: String, onError: (String?) -> Unit): Flow<ContactResponse> {
        return flow {
            val userInfo = client.getAppService(token)
            userInfo.suspendOnSuccess {
                if (data.code == 200 && data.data != null) {
                    emit(data.data!!)
                } else {
                    onError(data.message)
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun getAppInfo(onError: (String?) -> Unit): Flow<AppInfo> = flow {
        val userInfo = client.appInfo(AppUtils.getAppVersionName(), 2)
        userInfo.suspendOnSuccess {
            if (data.code == 200 && data.data != null) {
                UserManager.saveAppInfo(data.data)
                emit(data.data!!)
            } else {
                onError(data.message)
            }
        }.onFailure {
            onError(message())
        }
    }.flowOn(ioDispatcher)

    /**
     * 获取用户信息
     */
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

//    override suspend fun getUseDetail(token: String): UserInfo? {
//        return client.userInfo(token).getOrNull()?.data
//    }

    override fun redeemCode(redemptionCode: String, onError: (String?) -> Unit): Flow<String> {
        return flow {
            val redeemCodeRequestBody = JSONObject().apply {
                put("code", redemptionCode)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            val redeemCode = client.redeemCode(TokenManager.getToken()!!, redeemCodeRequestBody)
            redeemCode.suspendOnSuccess {
                if (data.code == 200) {
                    emit(data.info?.toString() ?: "兑换成功")

                    // 兑换成功,刷新用户信息
//                    val token = TokenManager.getToken() ?: ""
//                    val userInfo = client.userInfo(token).getOrNull()?.data
//                    UserManager.saveUserInfo(userInfo)
                } else {
                    onError(data.message)
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun getAppUpdate(version: String): Flow<AppUpgrade> = flow {
        var requestBody = JSONObject().apply {
            put("appType", "android")
            put("version", version)
        }.toRequestBody("application/json".toMediaTypeOrNull())
        val response = client.getAppUpdate(requestBody)
        response.suspendOnSuccess {
            if (data.code == 200 && data.data != null) {
                emit(data.data!!)
            }
        }
    }.flowOn(ioDispatcher)


//    override fun getAppList() = flow {
//        val channel = Channel.getDefault().channel
//        val appListRequestBody = JSONObject().apply {
//            put("channel", channel)
//            put("status", 4)
//            put("platform", "android")
//        }.toRequestBody("application/json".toMediaTypeOrNull())
//
//        val appList = client.getAppList(appListRequestBody)
//        appList.suspendOnSuccess {
//            if (data.code == 0 && data.data != null) {
//                data.data?.app?.firstOrNull()?.let { updateInfo ->
//                    val versionCode = AppUtils.getAppVersionCode()
//                    if (versionCode < updateInfo.appVersion) {
//                        emit(updateInfo)
//                    }
//                }
//            }
//        }
//    }.flowOn(ioDispatcher)

    override fun queryOrderState(
        orderNumber: String,
        onError: (String?) -> Unit
    ): Flow<PayOrderInfo> {
        return flow {
            val requestBody = JSONObject().apply {
                put("order_number", orderNumber)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.queryOrderState(requestBody).suspendOnSuccess {
                if (data.code == 0 && data.data != null) {
                    emit(data.data!!)
                } else {
                    onError(data.info?.toString())
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun getMessageNotifyListData(): Flow<List<SystemMessage>> {
        return flow {
            client.getMessageNotifyListData().suspendOnSuccess {
                if (data.code == 0 && data.data != null) {
                    emit(data.data!!)
                }
            }.onFailure {
                Logger.i(message())
            }
        }.flowOn(ioDispatcher)
    }

    override fun checkCancellationState(onError: (String?) -> Unit): Flow<Boolean> {
        return flow {
            val requestBody = JSONObject().apply {
                put("token", TokenManager.getToken())
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.checkCancellationState(requestBody).suspendOnSuccess {
                if (data.code == 0 && data.data?.isExists == true) {
                    emit(true)
                } else {
                    emit(false)
                }
            }.onFailure {
                onError(message())
            }
        }.flowOn(ioDispatcher)
    }

    /**
     * 注销账号
     */
    override fun cancellationSubmit(): Flow<Boolean> {
        return flow {
            val requestBody = JSONObject().apply {
                put("token", TokenManager.getToken())
            }.toRequestBody("application/json".toMediaTypeOrNull())
            val result = client.cancellationSubmit(requestBody).getOrNull()
            if (result?.code == 0) {
                emit(true)
            } else {
                emit(false)
            }
        }.flowOn(ioDispatcher)
    }

    override fun cancellationCancel(): Flow<Boolean> {
        return flow {
            val requestBody = JSONObject().apply {
                put("token", TokenManager.getToken())
            }.toRequestBody("application/json".toMediaTypeOrNull())

            val result = client.cancellationCancel(requestBody).getOrNull()
            if (result?.code == 0) {
                emit(true)
            } else {
                emit(false)
            }
        }.flowOn(ioDispatcher)
    }

//    /**
//     * 绑定身份证信息
//     */
//    override fun authenticationInfo(
//        name: String,
//        idCard: String,
//        onError: (String?) -> Unit
//    ): Flow<Boolean> {
//        return flow {
//            val requestBody = JSONObject().apply {
//                put("operate", 3)
//                put("name", name)
//                put("idcard", idCard)
//            }.toRequestBody("application/json".toMediaTypeOrNull())
//            client.authenticationInfo(requestBody).suspendOnSuccess {
//                if (data.code == 0) {
//                    emit(true)
//                } else {
//                    onError(data.info.toString())
//                }
//            }.onFailure {
//                onError(NetworkConstant.NETWORK_ERROR)
//            }
//        }.flowOn(ioDispatcher)
//    }

    override fun getPayEntranceApp(payEntrancePosition: Int) = flow {
        val userInfo = UserManager.getUserInfo()

        userInfo ?: return@flow

        val userType = ""
//        val userType = userInfo.userType.toString()
        val channel = Channel.getDefault().channel
        val userKind = ""
        val requestBody = JSONObject().apply {
            put("position", payEntrancePosition)
            put("user_type", userType)
            put("channel_id", channel)
            put("user_kind", userKind)
            put("platform", "android")
        }.toRequestBody("application/json".toMediaTypeOrNull())

        client.getPayEntranceApp(requestBody).suspendOnSuccess {
            if (data.code == 0 && data.data != null) {
                emit(data.data!!)
            }
        }
    }.flowOn(ioDispatcher)

    override fun checkUserAuthentication(
        realName: String,
        idCard: String,
        onFailure: (String?) -> Unit
    ): Flow<Any?> = flow {
        val requestBody = JSONObject().apply {
            put("realName", realName)
            put("idCard", idCard)
        }.toRequestBody("application/json".toMediaTypeOrNull())
        val token = TokenManager.getToken()!!
        client.verifier(token, requestBody).suspendOnSuccess {
            if (data.code == 200) {
                emit(data.data)
            } else {
                onFailure(data.message)
            }
        }.onFailure {
            onFailure(message())
        }
    }.flowOn(ioDispatcher)


    /**
     * 检测用户的防沉迷
     */
//    override fun checkUserAuthentication(onError: (String?) -> Unit): Flow<PreventIndulgeInfo> {
//        return flow {
//            val channel = Channel.getDefault().channel
//
//            val preventIndulgeBody = JSONObject().apply {
//                put("channel", channel)
//                put("platform", "android")
//            }.toRequestBody("application/json".toMediaTypeOrNull())
//
//            client.getPreventIndulgeApp(preventIndulgeBody)
//                .suspendOnSuccess {
//                    val preventIndulgeInfo = data.data?.firstOrNull()
//                    if (preventIndulgeInfo != null) {
//                        emit(preventIndulgeInfo)
//                    } else {
//                        onError("没有找到合适的防沉迷系统开关")
//                    }
//                }.onFailure {
//                    onError(message())
//                }
//        }.flowOn(ioDispatcher)
//    }

    /**
     * 签到
     */
    override fun everyDaySign(operate: Int): Flow<Int> {
        return flow {
            val requestBody = JSONObject().apply {
                put("operate", operate)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.everyDaySign(requestBody)
                .suspendOnSuccess {
                    emit(data.code)
                }.onFailure {
                    val message = message()
                    Logger.i("everyDaySign $message")
                }
        }.flowOn(ioDispatcher)
    }

    /**
     * 获取QQ群信息
     */
    override fun getQQGroupInfo(): Flow<QQGroupConfig> {
        return flow {
            client.qqGroupConfig()
                .suspendOnSuccess {
                    emit(data)
                }.onFailure {
                    val message = message()
                    Logger.i("qqGroupConfig $message")
                }
        }.flowOn(ioDispatcher)
    }

    /**
     * 获取当前的渠道详情
     */
    private suspend fun getChannelInfo(channel: String) {
        val requestBody = JSONObject().apply {
            put("channel", channel)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        val userCharge2 = client.getChannelInfo(requestBody).getOrNull()?.isUserCharge2 ?: 0
        Channel.getDefault().setUserCharge2(userCharge2)
    }

    override fun appPay(paramsInfo: JSONObject, onError: (String) -> Unit): Flow<PayDto> {
        return flow {

            val type = paramsInfo.getString("type")
            val requestBody = if (type == "card") {
                // 这里是适用于购买道具卡的场景
                val cardId = paramsInfo.getInt("card_id")
                val cardCount = paramsInfo.getInt("card_count")
                val inputMoney = paramsInfo.getDouble("input_money")
                val positionId = paramsInfo.getDouble("position_id")

                JSONObject().apply {
                    put("terminal", "Android")
                    put("channel", "alipay")
                    put("method", "app")
                    put("card_id", cardId)
                    put("card_count", cardCount)
                    put("input_money", inputMoney)
                    put("position_id", positionId)
                }.toString().toRequestBody("application/json".toMediaTypeOrNull())
            } else {

                val positionId = paramsInfo.getDouble("position_id")

                JSONObject().apply {
                    put("terminal", "Android")
                    put("channel", "alipay")
                    put("method", "app")
                    put("product_id", paramsInfo.getInt("product_id"))
                    put("position_id", positionId)
                }.toString().toRequestBody("application/json".toMediaTypeOrNull())
            }

            client.appPay(requestBody).suspendOnSuccess {
                val payDto = data.data
                if (data.code == 0 && payDto != null) {
                    emit(payDto)
                } else {
                    onError(data.message)
                }
            }.onFailure {
                onError(NetworkConstant.NETWORK_ERROR)
            }
        }.flowOn(ioDispatcher)
    }

    override suspend fun listChargeOrder(positionId: Int): Int {
        val requestBody = JSONObject().apply {
            put("position_id", positionId)
            put("platform", "android")
        }.toRequestBody("application/json".toMediaTypeOrNull())
        return client.listChargeOrder(requestBody).getOrNull()?.data?.status ?: 0
    }

    /**
     * 获取首页悬浮球广告位
     */
    override fun getFloatBallAd() = flow {
        // 判断首充是否购买，如果首充没购买的情况下，再获取悬浮球广告位
        var payEntranceOrderStatus = client.getPayEntranceOrderStatus(JSONObject().apply {
            put("position_id", PayEntrancePosition.FIRST_PAY_1)
        }.toRequestBody("application/json".toMediaTypeOrNull())).getOrNull()?.data?.isPaidOrder
            ?: false

        if (payEntranceOrderStatus) {
            return@flow
        }

        payEntranceOrderStatus = client.getPayEntranceOrderStatus(JSONObject().apply {
            put("position_id", PayEntrancePosition.SUSPENSION_WINDOW)
        }.toRequestBody("application/json".toMediaTypeOrNull())).getOrNull()?.data?.isPaidOrder
            ?: false

        Logger.i("payEntranceOrderStatus: $payEntranceOrderStatus")

        if (payEntranceOrderStatus) {
            return@flow
        }

        getPayEntranceApp(PayEntrancePosition.SUSPENSION_WINDOW).collect {
            emit(it)
        }
    }.flowOn(ioDispatcher)

    override suspend fun getPayEntranceOrderStatus(positionId: Int): Boolean {
        val payEntranceOrderStatus = client.getPayEntranceOrderStatus(JSONObject().apply {
            put("position_id", positionId)
        }.toRequestBody("application/json".toMediaTypeOrNull())).getOrNull()?.data?.isPaidOrder
            ?: false
        return payEntranceOrderStatus
    }

}