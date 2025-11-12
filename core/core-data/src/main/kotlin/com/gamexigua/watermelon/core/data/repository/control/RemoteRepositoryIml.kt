package com.gamexigua.watermelon.core.data.repository.control

import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import com.gamexigua.watermelon.core.model.game.KeyboardInfo
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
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
import me.jessyan.retrofiturlmanager.RetrofitUrlManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class RemoteRepositoryIml @Inject constructor(
    private val client: LePlayClient,
    private val currentConnectConfigDao: CurrentConnectConfigDao,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : RemoteRepository {

    private val START_FREE_TIME = "00:00:00"
    private val END_FREE_TIME = "16:00:00"

    /**
     * 获取用户使用的详情
     */
    override fun getUserDetail() = flow {
        val userId = UserManager.getUserInfo()?.userId ?: ""

        val currentConnectConfig = currentConnectConfigDao.getCurrentConnectConfig()

        // 获取当前连接的 connectId
        val irdcWSAddress = currentConnectConfig.irdcWSAddress

        if (irdcWSAddress.isEmpty()) {
            return@flow
        }

        val roomIp = irdcWSAddress.split(":").first()
        if (roomIp.isEmpty()) {
            return@flow
        }

        RetrofitUrlManager.getInstance().putDomain("LogoutRemote", "http://$roomIp:11111")

        val sessionRequestBody = JSONObject().apply {
            put("hostname", userId)
            put("token", TokenManager.getToken())
            put("is_cloud_game", true)
        }.toRequestBody("application/json".toMediaTypeOrNull())

        val connectId = client.getSessionStr(sessionRequestBody).getOrNull()?.message

        if (connectId.isNullOrEmpty()) {
            return@flow
        }

        val userDetailRequestBody = JSONObject().apply {
            put("connect_id", connectId)
        }.toRequestBody("application/json".toMediaTypeOrNull())

        client.getUseDetail(userDetailRequestBody)
            .suspendOnSuccess {
                val resultCode = data.code
                val loginData = data.data
                if (resultCode == 0 && loginData != null) {
                    emit(loginData)
                }
            }
            .onFailure {
                Logger.i("get UseDetail ${message()}")
            }
    }.flowOn(ioDispatcher)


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

    override fun checkUserExistsWhite() = flow {
        val phone = UserManager.getUserInfo()?.phone ?: ""
        val requestBody = JSONObject().apply {
            put("phone", phone)
        }.toRequestBody("application/json".toMediaTypeOrNull())

        client.checkUserExistsWhite(requestBody)
            .suspendOnSuccess {
                val info = data.data?.toString()
                if (!info.isNullOrEmpty()) {
                    val exists = JSONObject(info).getBoolean("exists")
                    emit(exists)
                } else {
                    emit(false)
                }
            }
    }.flowOn(ioDispatcher)

    override fun loginOut(): Flow<Any?> {
        return flow {
            val token = TokenManager.getToken()!!
            client.loginOut(token)
                .suspendOnSuccess {
                    emit(data.data)
                }
                .onFailure {
                    Logger.i("get loginOut ${message()}")
                }
        }.flowOn(ioDispatcher)
    }

    override fun getKeyboardCategoryList(): Flow<List<KeyboardCategory>> {
        return flow {
            client.getKeyboardCategoryList()
                .suspendOnSuccess {
                    if (data.code == 0 && data.data != null) {
                        emit(data.data!!)
                    }
                }
        }.flowOn(ioDispatcher)
    }

    override fun getKeyboardByCategoryId(categoryId: Int): Flow<List<KeyboardInfo>> {
        return flow {
            val requestBody = JSONObject().apply {
                put("hot_key_id", categoryId)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            client.getKeyboardByCategoryId(requestBody)
                .suspendOnSuccess {
                    if (data.code == 0 && data.data != null) {
                        emit(data.data!!)
                    }
                }
        }.flowOn(ioDispatcher)
    }

    override fun uploadKeyboard(categoryId: Int, keyboardConfig: String, keyboardName: String) =
        flow {
            val requestBody = JSONObject().apply {
                put("hotkey_id", categoryId)
                put("hotkey_name", keyboardName)
                put("keyboard", keyboardConfig)
            }.toRequestBody("application/json".toMediaTypeOrNull())

            val resultCode = client.uploadKeyboard(requestBody).getOrNull()?.code
            emit(resultCode == 0)
        }.flowOn(ioDispatcher)

    override fun getTimestamp() = flow {
        client.getServerTimestamp().suspendOnSuccess {
            emit(data.data.time)
        }
    }.flowOn(ioDispatcher)

    override fun getUserChargebackTime() = flow {
        var serverTime = client.getServerTimestamp().getOrNull()?.data?.time
        if (serverTime.isNullOrEmpty()) {
            // 使用本地时长
            serverTime = System.currentTimeMillis().toString()
        }

        // 获取当前的 useDetail
        val userId = UserManager.getUserInfo()?.userId ?: ""

        val currentConnectConfig = currentConnectConfigDao.getCurrentConnectConfig()

        // 获取当前连接的 connectId
        val irdcWSAddress = currentConnectConfig.irdcWSAddress
        if (irdcWSAddress.isEmpty()) {
            return@flow
        }

        val roomIp = irdcWSAddress.split(":").first()
        if (roomIp.isEmpty()) {
            return@flow
        }

        RetrofitUrlManager.getInstance().putDomain("LogoutRemote", "http://$roomIp:11111")

        val sessionRequestBody = JSONObject().apply {
            put("hostname", userId)
            put("token", TokenManager.getToken())
            put("is_cloud_game", true)
        }.toRequestBody("application/json".toMediaTypeOrNull())

        val connectId = client.getSessionStr(sessionRequestBody).getOrNull()?.message

        if (connectId.isNullOrEmpty()) {
            return@flow
        }

        val userDetailRequestBody = JSONObject().apply {
            put("connect_id", connectId)
        }.toRequestBody("application/json".toMediaTypeOrNull())

        val useDetail = client.getUseDetail(userDetailRequestBody).getOrNull()
        if (useDetail == null || useDetail.code != 0 || useDetail.data == null) {
            return@flow
        }

        // 使用的时长
        val useTimeValue = useDetail.data!!.timeValue

        // 判断当前的时间是否在规定的免费时间段之内  00：00 - 16：00
        /**
         * 获取实际的游玩计费时间
         * 1. 如果时间在 00：00 - 16：00 之内，则不统计，只统计 00：00 - 16：00 之外的
         */

        val serverTimeMillis = serverTime.toLong()

        // 计算计费时间
        val chargebackTime = calculateChargebackTime(serverTimeMillis, useTimeValue)

        if (chargebackTime != useTimeValue) {
            // 说明玩的时间段有占在 $START_FREE_TIME 和 $END_FREE_TIME
            if (useDetail.data!!.userCharge2IsUseCoin == 1) {
                val jsonObject = JSONObject().apply {
                    put("chargebackTime", useTimeValue)
                    put("useTimeValue", useTimeValue)
                }
                emit(jsonObject)
                return@flow
            }
        }

        val jsonObject = JSONObject().apply {
            put("chargebackTime", chargebackTime)
            put("useTimeValue", useTimeValue)
        }

        emit(jsonObject)
    }.flowOn(ioDispatcher)

    private fun calculateChargebackTime(serverTime: Long, useTimeValue: Long): Long {
        val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val serverTimeStr = format.format(Date(serverTime))

        // 计算开始时间和结束时间
        val endTime = serverTimeStr
        val startTime = format.format(Date(serverTime - useTimeValue * 1000L))

        // 计算在免费时间段内的使用时间
        val freeUseTime = calculateFreeUseTime(START_FREE_TIME, END_FREE_TIME, startTime, endTime)

        Logger.i("useTimeValue: $useTimeValue freeUseTime: $freeUseTime useTimeValue - freeUseTime: ${useTimeValue - freeUseTime}")

        // 计算计费时间
        return useTimeValue - freeUseTime
    }

    private fun calculateFreeUseTime(
        start: String,
        end: String,
        startTime: String,
        endTime: String
    ): Int {
        Logger.i("calculateFreeUseTime start: ${start} end: $end startTime: $startTime endTime: $endTime")
        val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

        // 将时间转换为 Date 对象
        val freeStartTime = format.parse(start)
        val freeEndTime = format.parse(end)
        var userStartTime = format.parse(startTime)
        var userEndTime = format.parse(endTime)

        // 如果用户的使用时间跨越了午夜，则需要将结束时间推迟到第二天
        if (userStartTime.after(userEndTime)) {
            val calendar = Calendar.getInstance()
            calendar.time = userEndTime
            calendar.add(Calendar.DATE, 1)
            userEndTime = calendar.time
        }

        // 计算在免费时间段内的使用时间
        var freeUseTime = 0
        if (userStartTime.before(freeEndTime) && userEndTime.after(freeStartTime)) {
            if (userStartTime.before(freeStartTime)) {
                userStartTime = freeStartTime
            }
            if (userEndTime.after(freeEndTime)) {
                userEndTime = freeEndTime
            }
            freeUseTime = ((userEndTime.time - userStartTime.time) / 1000).toInt()
        }

        return freeUseTime
    }
}