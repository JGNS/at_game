package com.gamexigua.watermelon.core.common.manage

import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.tencent.mmkv.MMKV

object MouseSensitivityManage {

    /**
     * 默认鼠标灵敏度档位
     */
    const val DEFAULT_SENSITIVE_GEAR = 10

    val processPercentage = listOf(0.7f, 0.8f, 0.9f, 1f, 1.1f, 1.2f, 1.3f)


    /**
     * 保存鼠标灵敏度档位
     */
    fun saveMouseSensitivityGear(mouseSensitiveGear: Int) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(MMKVTag.MOUSE_SENSITIVITY, mouseSensitiveGear)
    }

    /**
     * 获取鼠标灵敏度档位
     */
    fun getMouseSensitivityGear(): Int {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeInt(MMKVTag.MOUSE_SENSITIVITY, DEFAULT_SENSITIVE_GEAR)
    }

    fun getCurrentMouseSensitivityPer(): Float {
        val mouseSensitivityGear = getMouseSensitivityGear()
        return processPercentage[mouseSensitivityGear]
    }
}