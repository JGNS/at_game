package com.gamexigua.watermelon.core.common.manage

import com.gamexigua.watermelon.core.common.constant.HTTP_REFRESH_TOKEN_INFO
import com.gamexigua.watermelon.core.common.constant.HTTP_TOKEN_EXPIRES_IN
import com.gamexigua.watermelon.core.common.constant.HTTP_TOKEN_INFO
import com.tencent.mmkv.MMKV

/**
 * token 管理类
 */
object TokenManager {

    /**
     * 保存token
     */
    fun saveToken(token: String) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(HTTP_TOKEN_INFO, token)
    }

    fun saveRefreshToken(token: String) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(HTTP_REFRESH_TOKEN_INFO, token)
    }

    fun saveExpiresIn(time: Long) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(HTTP_TOKEN_EXPIRES_IN, time)
    }

    /**
     * 获取token
     */
    fun getToken(): String? {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeString(HTTP_TOKEN_INFO, "")
    }

    fun getRefreshToken(): String? {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeString(HTTP_REFRESH_TOKEN_INFO, "")
    }

    fun getExpiresIn(): Long? {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeLong(HTTP_TOKEN_EXPIRES_IN, 0)
    }

    /**
     * 清除Cookies
     */
    fun clearToken() {
        saveToken("")
        saveRefreshToken("")
        saveExpiresIn(0)
    }
}