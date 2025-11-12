package com.gamexigua.watermelon.control.utils

import com.tencent.mmkv.MMKV
import org.json.JSONObject

object KeybordControlUtils {
//    private const val KEY_KEYBOARD_SHOW = "keyboard_state" // 存储键盘状态的key
    private val kv = MMKV.defaultMMKV()
    private const val KEY_ALL = "keyboard_state_map"
    private const val KB_HIDE = "keyboard_hide"

//    /** 保存键盘状态到 MMKV */
//    fun saveKeyboardState(isOpen: Boolean) {
//        kv.encode(KEY_KEYBOARD_SHOW, isOpen)
//    }
//
//    /** 获取上次键盘是否打开 */
//    fun wasKeyboardShow(): Boolean {
//        return kv.decodeBool(KEY_KEYBOARD_SHOW, true)
//    }

    fun setKeyboardOpen(gameId: String, isOpen: Boolean) {
        val map = getAllStates().toMutableMap()
        map[gameId] = isOpen
        kv.encode(KEY_ALL, JSONObject(map as Map<*, *>).toString())
    }

    fun isKeyboardOpen(gameId: String): Boolean {
        val map = getAllStates()
        return map[gameId] ?: false
    }

    private fun getAllStates(): Map<String, Boolean> {
        val json = kv.decodeString(KEY_ALL, "{}")
        val obj = JSONObject(json)
        val map = mutableMapOf<String, Boolean>()
        obj.keys().forEach { key ->
            map[key] = obj.optBoolean(key, false)
        }
        return map
    }
}