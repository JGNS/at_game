package com.gamexigua.watermelon.core.data.repository

import androidx.annotation.WorkerThread
import com.gamexigua.watermelon.core.model.BaseResultV1
import com.gamexigua.watermelon.core.model.login.Login
import com.gamexigua.watermelon.core.model.login.LoginResponse
import kotlinx.coroutines.flow.Flow

interface LoginRepository {

    @WorkerThread
    fun getVerificationCode(
        phone: String,
        onError: (String?) -> Unit
    ): Flow<BaseResultV1<Any?>>

    @WorkerThread
    fun checkSmsCode(phone: String, smsCode: String, onError: (String?) -> Unit): Flow<Boolean>

//    @WorkerThread
//    fun loginByCode(
//        phone: String,
//        code: String,
//        channel: String,
//        imei: String,
//        loginKind: Int,
//        onError: (String?) -> Unit
//    ): Flow<Login>

    fun loginByCodeNew(
        phone: String,
        code: String,
        inviteCode: String,
        onError: (String?) -> Unit
    ): Flow<LoginResponse>


    @WorkerThread
    fun oneKeyLogin(
        oneKeyLoginToken: String,
        onError: (String?) -> Unit
    ): Flow<Login>

    @WorkerThread
//    fun wxLogin(wxResultCode: String, onError: (String) -> Unit): Flow<BaseResultV1<Login>>
    fun wxLogin(wxResultCode: String,inviteCode:String, onError: (String) -> Unit): Flow<BaseResultV1<LoginResponse>>
//    @WorkerThread
//    fun wxLogin(wxOpenId: String, wxUnionId: String, onError: (String) -> Unit): Flow<BaseResultV1<Login>>

    @WorkerThread
    fun qqLogin(qqOpenId: String, onError: (String) -> Unit): Flow<BaseResultV1<Login>>

    @WorkerThread
    fun wxBind(phone: String, code: String,  onError: (String) -> Unit): Flow<BaseResultV1<Any?>>

    @WorkerThread
    fun bindPhoneWithCode(
        phone: String,
        code: String,
        wxOpenId: String,
        wxUnionId: String,
        qqOpenId: String,
        onError: (String) -> Unit
    ): Flow<BaseResultV1<Login>>

    @WorkerThread
    fun loginPhoneWithOneKeyLoginToken(
        phone: String,
        wxOpenId: String,
        wxUnionId: String,
        qqOpenId: String,
        oneKeyLoginToken: String,
        onError: (String) -> Unit
    ): Flow<BaseResultV1<Login>>
}