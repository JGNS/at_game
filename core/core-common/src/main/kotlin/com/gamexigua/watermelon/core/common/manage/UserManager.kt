package com.gamexigua.watermelon.core.common.manage

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.gamexigua.watermelon.core.common.constant.APP_INFO_DATA
import com.gamexigua.watermelon.core.common.constant.LoginData
import com.gamexigua.watermelon.core.common.constant.USER_INFO_DATA
import com.gamexigua.watermelon.core.model.login.AppInfo
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.tencent.mmkv.MMKV
import java.util.logging.Logger

object UserManager {
    private var mmkv = MMKV.defaultMMKV()
    private val userLiveData = MutableLiveData<UserInfo?>()
    private val appLiveData = MutableLiveData<AppInfo?>()

//    fun saveLoginInfo(loginData: LoginResponse) {
//        var result = mmkv.encode(LoginData, loginData)
//    }
//
//    fun getLoginInfo(): LoginResponse? {
//        var response= mmkv.decodeParcelable(LoginData, LoginResponse::class.java)
//        Log.d("getUserInfo", "dncode result = $response")
//        return response
//    }

    fun saveAppInfo(info: AppInfo?) {
        var result = mmkv.encode(APP_INFO_DATA, info)
        Log.d("getAppInfo", "encode result = $result")
        if (appLiveData.hasObservers()) {
            appLiveData.postValue(info)
        }
    }

    fun getAppInfo(): AppInfo? {
        var info = mmkv.decodeParcelable(APP_INFO_DATA, AppInfo::class.java)
        Log.d("MMKV", "UserManager.getAppInfo: $info")
        return info
    }

    /**
     * 保存用户信息
     * @param user
     */
    fun saveUserInfo(user: UserInfo?) {
        var result = mmkv.encode(USER_INFO_DATA, user)
        Log.d("getUserInfo", "encode result = $result")
        if (userLiveData.hasObservers()) {
            userLiveData.postValue(user)
        }
    }

    /**
     * 获取用户信息
     * @return User
     */
    fun getUserInfo(): UserInfo? {
        var userInfo = mmkv.decodeParcelable(USER_INFO_DATA, UserInfo::class.java)
        Log.d("MMKV", "UserManager.getUserInfo: $userInfo")
        return userInfo
    }

    /**
     * 清除用户信息
     */
    fun clearUserInfo() {
        mmkv.encode(USER_INFO_DATA, "")
        if (userLiveData.hasObservers()) {
            userLiveData.postValue(null)
        }
    }

    /**
     * 获取用户LiveData
     * @return LiveData<User>
     */
    fun getUserLiveData(): LiveData<UserInfo?> {
        return userLiveData
    }
    fun getAppLiveData(): LiveData<AppInfo?> {
        return appLiveData
    }

}