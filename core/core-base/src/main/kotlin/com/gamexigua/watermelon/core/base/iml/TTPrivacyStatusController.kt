package com.gamexigua.watermelon.core.base.iml

import com.bytedance.sdk.openadsdk.TTCustomController
import com.gamexigua.watermelon.core.base.BuildConfig
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.tencent.mmkv.MMKV
import com.gamexigua.watermelon.channel.Channel

/**
 * 控制穿山甲广告位的广告权限获取
 */
class TTPrivacyStatusController : TTCustomController() {

    private var privacyStatus = false

    override fun isCanUseLocation(): Boolean {
        return getPrivacyStatus()
    }

    override fun isCanUsePermissionRecordAudio(): Boolean {
        return getPrivacyStatus()
    }

    override fun isCanUsePhoneState(): Boolean {
        return getPrivacyStatus()
    }

    override fun isCanUseWifiState(): Boolean {
        return getPrivacyStatus()
    }

    override fun isCanUseWriteExternal(): Boolean {
        return getPrivacyStatus()
    }

    override fun isCanUseAndroidId(): Boolean {
        return getPrivacyStatus()
    }

    private fun getPrivacyStatus(): Boolean {
        if (privacyStatus) {
            return true
        }

        privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
        return privacyStatus
    }

    /**
     * 开发者可以传入oaid
     *  信通院OAID的相关采集——如何获取OAID：
     * 1. 移动安全联盟官网http://www.msa-alliance.cn/
     * 2. 信通院统一SDK下载http://msa-alliance.cn/col.jsp?id=120
     * @return oaid
     */
    override fun getDevOaid(): String {
        if (BuildConfig.DEBUG) {
            return TTAdSdkConfig.DEV_OAID
        }
        return Channel.getDefault().oaid
    }

    override fun userPrivacyConfig(): MutableMap<String, Any> {
        val hashMapOf = hashMapOf<String, Any>()
        hashMapOf.put("mcod","0");
        return hashMapOf
    }
}