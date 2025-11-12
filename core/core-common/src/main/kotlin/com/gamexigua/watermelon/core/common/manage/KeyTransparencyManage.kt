package com.gamexigua.watermelon.core.common.manage

import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.tencent.mmkv.MMKV

/**
 * 虚拟按键透明度
 */
object KeyTransparencyManage {

    /**
     * 获取清晰度
     */
    fun getKeyTransparency(): Int {
        return MMKV.defaultMMKV().decodeInt(MMKVTag.KEY_TRANSPARENCY, 100)
    }

    fun saveKeyTransparency(keyTransparency: Int) {
        MMKV.defaultMMKV().encode(MMKVTag.KEY_TRANSPARENCY, keyTransparency)
    }
}