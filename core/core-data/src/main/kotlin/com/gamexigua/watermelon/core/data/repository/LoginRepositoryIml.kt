package com.gamexigua.watermelon.core.data.repository

import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.NetworkConstant
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.model.BaseResultV1
import com.gamexigua.watermelon.core.model.login.Login
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.toRequestBody
import com.orhanobut.logger.Logger
import com.skydoves.sandwich.ApiResponse
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

class LoginRepositoryIml @Inject constructor(
    private val client: LePlayClient,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : LoginRepository {

    override fun getVerificationCode(phone: String, onError: (String?) -> Unit) = flow {
        val requestBody = verificationCodeRequestBody(phone)
        val response = client.getVerificationCode(requestBody)
        response.suspendOnSuccess {
            emit(data)
        }.onFailure {
            onError(NetworkConstant.NETWORK_ERROR)
        }
    }.flowOn(ioDispatcher)

    /**
     * 校验短信验证码
     */
    override fun checkSmsCode(phone: String, smsCode: String, onError: (String?) -> Unit) = flow {
        val requestBody = JSONObject().apply {
            put("phone", phone)
            put("code", smsCode)
        }.toRequestBody("application/json".toMediaTypeOrNull())

        client.checkSmsCode(requestBody).suspendOnSuccess {
            if (data.code == 0) {
                emit(true)
            } else {
                onError(data.info.toString())
            }
        }.onFailure {
            onError(NetworkConstant.NETWORK_ERROR)
        }
    }.flowOn(ioDispatcher)

    private fun verificationCodeRequestBody(phone: String): RequestBody {
        val json = JSONObject().apply {
            put("phone", phone)
        }
        return json.toString().toRequestBody("application/json".toMediaTypeOrNull())
//        val timestamp = System.currentTimeMillis() / 1000
//        val smsV2Map = sortedMapOf<String, Any>().apply {
//            put("phone", phone)
//            put("template_kind", 0)
//            put("type", 1)
//            put("platform", "android")
//            put("kind", AppConstant.LOGIN_KIND)
//            put("timestamp", timestamp)
//        }
//
//        val signSb = StringBuilder()
//        smsV2Map.entries.forEach { smsV2Info ->
//            signSb.append(smsV2Info.key).append("=").append(smsV2Info.value).append("&")
//        }
//        signSb.deleteCharAt(signSb.length - 1)
//
//        val SMS_PRIVATE_KEY =
//            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAjs9W0qLWft" +
//                    "3ZaaD1EoO0cczcfiRo5qOpNZgy265h1Sf2/u35u3Mh/D/sNj/0" +
//                    "mS5nvY+/PRmmhOTxrPKhUKP8l9Ym4rB78Cod0M01nv8QXRnQTeZ" +
//                    "c7F6ApmVkFOi8IjxdhiVlbjyGoVO/qWAv3QmtXMTizfoBqMI3dH" +
//                    "FmMzfI3BIxLoUDaxRqXpcSxrJAnaG4rzmfzhqpbGJX0dliNNJg4" +
//                    "NKvDiTMn+YTsjmHkymFDBFPTZchToLcL7k9OQSnhlfNBgR/RYml" +
//                    "lOdQAuo039oWCQqEa6Q29erSQ06LUE71P93XWkK829p0Be/WkX+" +
//                    "6OZSpIfOu6YoJ+RCG8Y5UcDfYywIDAQAB"
//
//        val publicKeyDecode = EncodeUtils.base64Decode(SMS_PRIVATE_KEY.toByteArray())
//        val encryptRSABytes = EncryptUtils.encryptRSA(
//            signSb.toString()
//                .toByteArray(StandardCharsets.UTF_8), publicKeyDecode, 1024, "RSA/None/PKCS1Padding"
//        )
//        val sign = EncodeUtils.base64Encode2String(encryptRSABytes)
//
//        smsV2Map["sign"] = sign
//
//        val json = JSONObject(smsV2Map).toString()
//
//        return json.toRequestBody("application/json".toMediaTypeOrNull())
    }

//    override fun loginByCode(
//        phone: String,
//        code: String,
//        channel: String,
//        imei: String,
//        loginKind: Int,
//        onError: (String?) -> Unit
//    ) =
//        flow {
//            val loginRequestBody = loginRequestBody(phone, code, channel, imei, loginKind)
//            val response = client.login(loginRequestBody)
//            response.suspendOnSuccess {
//                val resultCode = data.code
//                val loginData = data.data
//                if (resultCode == 0 && loginData != null) {
//                    emit(loginData)
//                } else {
//                    onError(data.message)
//                }
//            }.onFailure {
//                onError(NetworkConstant.NETWORK_ERROR)
//            }
//        }.flowOn(ioDispatcher)

    override fun loginByCodeNew(
        phone: String,
        code: String,
        inviteCode: String,
        onError: (String?) -> Unit
    ) = flow {
        val loginRequestBody = loginRequestBodyNew(phone, code, inviteCode)
        val response = client.loginNew(loginRequestBody)
        response.suspendOnSuccess {
            val resultCode = data.code
            val loginData = data.data
            if (resultCode == 200 && loginData != null) {
                emit(loginData)
            } else {
                onError(data.message)
            }
        }.onFailure {
            Logger.i("onFailure: ");
            onError(NetworkConstant.NETWORK_ERROR)
        }
    }.flowOn(ioDispatcher)

    private fun loginRequestBody(
        phone: String,
        code: String,
        channel: String,
        imei: String,
        loginKind: Int
    ): RequestBody {
        val requestBody = JSONObject().apply {
            put("phone", phone)
            put("code", code)
            put("channel", channel)
            put("platform", "android")
            put("imei", imei)
            put("kind", loginKind)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        return requestBody
    }

    private fun loginRequestBodyNew(
        phone: String,
        code: String,
        inviteCode: String
    ): RequestBody {
        val requestBody = JSONObject().apply {
            put("phone", phone)
            put("code", code)
            put("inviteCode", inviteCode)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        return requestBody
    }

    override fun oneKeyLogin(oneKeyLoginToken: String, onError: (String?) -> Unit) = flow {
        val channel = Channel.getDefault().channel
        val requestBody = JSONObject().apply {
            put("chuanglan_token", oneKeyLoginToken)
            put("channel", channel)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        val response = client.login(requestBody)
        response.suspendOnSuccess {
            val resultCode = data.code
            val loginData = data.data
            if (resultCode == 0 && loginData != null) {
                emit(loginData)
            } else {
                onError(data.message)
            }
        }.onFailure {
            onError(message())
        }
    }.flowOn(ioDispatcher)

    override fun wxLogin(wxResultCode: String, inviteCode: String, onError: (String) -> Unit) =
        flow {
            val requestBody = JSONObject().apply {
                put("kind", 1)
                put("code", wxResultCode)
                put("inviteCode", inviteCode)
                put("channel", Channel.getDefault().channel)
                put("platform", "android")
                put("imei", Channel.getDefault().oaid)
                put("kind", AppConstant.LOGIN_KIND)
            }.toRequestBody("application/json".toMediaTypeOrNull())
//        client.wxOauth(requestBody).suspendOnSuccess {
//            emit(data)
//        }.onFailure {
//            onError(NetworkConstant.NETWORK_ERROR)
//        }
            client.wxNewOauth(requestBody).suspendOnSuccess {
                emit(data)
            }.onFailure {
                onError(NetworkConstant.NETWORK_ERROR)
            }
        }.flowOn(ioDispatcher)

//    override fun wxLogin(wxOpenId: String, wxUnionId: String, onError: (String) -> Unit) = flow {
//        val requestBody = loginRequestBody2(1, wxOpenId = wxOpenId, wxUnionId = wxUnionId)
//        client.login(requestBody).suspendOnSuccess {
//            emit(data)
//        }.onFailure {
//            onError(NetworkConstant.NETWORK_ERROR)
//        }
//    }.flowOn(ioDispatcher)

    override fun qqLogin(qqOpenId: String, onError: (String) -> Unit) = flow {
        val loginRequestBody = loginRequestBody2(1, qqOpenId = qqOpenId)

        client.login(loginRequestBody).suspendOnSuccess {
            emit(data)
        }.onFailure {
            onError(NetworkConstant.NETWORK_ERROR)
        }
    }.flowOn(ioDispatcher)

    override fun bindPhoneWithCode(
        phone: String,
        code: String,
        wxOpenId: String,
        wxUnionId: String,
        qqOpenId: String,
        onError: (String) -> Unit
    ) =
        flow {
            val loginRequestBody = loginRequestBody2(
                2,
                phone = phone,
                code = code,
                wxOpenId = wxOpenId,
                wxUnionId = wxUnionId,
                qqOpenId = qqOpenId
            )

            client.login(loginRequestBody).suspendOnSuccess {
                emit(data)
            }.onFailure {
                onError(NetworkConstant.NETWORK_ERROR)
            }
        }.flowOn(ioDispatcher)

    override fun loginPhoneWithOneKeyLoginToken(
        phone: String,
        wxOpenId: String,
        wxUnionId: String,
        qqOpenId: String,
        oneKeyLoginToken: String,
        onError: (String) -> Unit
    ) = flow {
        val loginRequestBody = loginRequestBody2(
            2,
            phone = phone,
            chuanglanVToken = oneKeyLoginToken,
            wxOpenId = wxOpenId,
            wxUnionId = wxUnionId,
            qqOpenId = qqOpenId,
        )

        client.login(loginRequestBody).suspendOnSuccess {
            emit(data)
        }.onFailure {
            onError(NetworkConstant.NETWORK_ERROR)
        }
    }.flowOn(ioDispatcher)

    override fun wxBind(
        phone: String,
        code: String,
        onError: (String) -> Unit
    ) = flow {
        val requestBody = JSONObject().apply {
            put("phone", phone)
            put("code", code)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        client.bindPhone(TokenManager.getToken()!!, requestBody).suspendOnSuccess {
            emit(data)
        }.onFailure {
            onError(message())
        }

    }.flowOn(ioDispatcher)

//    private suspend fun bindPhone(
//        jsonObject: JSONObject,
//        phone: String,
//        channel: String,
//        oaid: String,
//        loginKind: Int
//    ): ApiResponse<BaseResultV1<Login>> {
//        val requestBody = jsonObject.apply {
//            put("phone", phone)
//            put("kind", loginKind)
//            put("type", 2)
//            put("channel", channel)
//            put("platform", "android")
//            put("imei", oaid)
//        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
//        return client.login(requestBody)
//    }

    private fun loginRequestBody2(
        type: Int,
        phone: String = "",
        code: String = "",
        wxOpenId: String = "",
        wxUnionId: String = "",
        qqOpenId: String = "",
        chuanglanToken: String = "",
        chuanglanVToken: String = "",
    ): RequestBody {
        val requestBody = JSONObject().apply {
            put("type", type)

            if (phone.isNotEmpty()) {
                put("phone", phone)
            }

            if (code.isNotEmpty()) {
                put("code", code)
            }

            if (wxOpenId.isNotEmpty()) {
                put("open_id", wxOpenId)
            }

            if (wxUnionId.isNotEmpty()) {
                put("wx_unionid", wxUnionId)
            }

            if (qqOpenId.isNotEmpty()) {
                put("qid", qqOpenId)
            }

            if (chuanglanToken.isNotEmpty()) {
                put("chuanglan_token", chuanglanToken)
            }

            if (chuanglanVToken.isNotEmpty()) {
                put("chuanglan_vtoken", chuanglanVToken)
            }

            put("channel", Channel.getDefault().channel)
            put("platform", "android")
            put("imei", Channel.getDefault().oaid)
            put("kind", AppConstant.LOGIN_KIND)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        return requestBody
    }
}