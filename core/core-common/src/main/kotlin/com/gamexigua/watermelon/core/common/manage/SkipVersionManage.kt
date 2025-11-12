package com.gamexigua.watermelon.core.common.manage

import com.tencent.mmkv.MMKV

object SkipVersionManage {
    const val MMKV_KEY = "skipVersion"

    /**
     * 保存需要跳过的版本
     */
    fun saveSkipVersion(skipVersionName: String) {
        val mmkv = MMKV.defaultMMKV()
        val skipVersionSet = mmkv.getStringSet(MMKV_KEY, mutableSetOf())
        skipVersionSet?.add(skipVersionName)
        mmkv.putStringSet(MMKV_KEY, skipVersionSet)
    }

    fun getSkipVersionSet(): MutableSet<String> {
        val mmkv = MMKV.defaultMMKV()
        val skipVersionSet = mmkv.getStringSet(MMKV_KEY, mutableSetOf())
        return skipVersionSet ?: mutableSetOf()
    }

    /**
     * 校验版本是否跳过
     */
    fun checkVersionSkip(versionName: String): Boolean {
        val mmkv = MMKV.defaultMMKV()
        val skipVersionSet = mmkv.getStringSet(MMKV_KEY, mutableSetOf())
        return skipVersionSet?.contains(versionName) ?: false
    }
}