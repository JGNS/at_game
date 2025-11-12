package com.gamexigua.watermelon.core.base.utils.keyboard

import android.util.SparseArray
import android.view.KeyEvent

/**
 * 这个类的作用是用来排除
 *
 * 在键盘最右边会同时相应的问题
 *
 * 原理就是通过 keycode 和 scancode 排除一些不必要的按键
 */
object ExcludeUsbKey {

    /**
     * 这里记录的是按键的 SCAN_CODE 值
     */
    var SCAN_KEYCODE_MOVE_END = 79
    var SCAN_KEYCODE_PAGE_DOWN = 81
    var SCAN_KEYCODE_MOVE_HOME = 71
    var SCAN_KEYCODE_PAGE_UP = 73
    var SCAN_KEYCODE_ENTER = 96

    // number 小键盘上的 上下左右
    var SCAN_KEYCODE_DPAD_UP = 72
    var SCAN_KEYCODE_DPAD_LEFT = 75
    var SCAN_KEYCODE_DPAD_RIGHT = 77
    var SCAN_KEYCODE_DPAD_DOWN = 80
    var SCAN_KEYCODE_INSERT = 82
    var SCAN_KEYCODE_FORWARD_DEL = 83
    var SCAN_KEYCODE_DPAD_CENTER = 76

    private val excludeSparseArray = object : SparseArray<Int>() {
        init {
            put(KeyEvent.KEYCODE_MOVE_END, SCAN_KEYCODE_MOVE_END)

            put(KeyEvent.KEYCODE_DPAD_UP, SCAN_KEYCODE_DPAD_UP)
            put(KeyEvent.KEYCODE_DPAD_DOWN, SCAN_KEYCODE_DPAD_DOWN)
            put(KeyEvent.KEYCODE_DPAD_LEFT, SCAN_KEYCODE_DPAD_LEFT)
            put(KeyEvent.KEYCODE_DPAD_RIGHT, SCAN_KEYCODE_DPAD_RIGHT)

            put(KeyEvent.KEYCODE_PAGE_DOWN, SCAN_KEYCODE_PAGE_DOWN)
            put(KeyEvent.KEYCODE_MOVE_HOME, SCAN_KEYCODE_MOVE_HOME)
            put(KeyEvent.KEYCODE_PAGE_UP, SCAN_KEYCODE_PAGE_UP)
            put(KeyEvent.KEYCODE_ENTER, SCAN_KEYCODE_ENTER)
            put(KeyEvent.KEYCODE_INSERT, SCAN_KEYCODE_INSERT)
            put(KeyEvent.KEYCODE_FORWARD_DEL, SCAN_KEYCODE_FORWARD_DEL)
            put(KeyEvent.KEYCODE_DPAD_CENTER, SCAN_KEYCODE_DPAD_CENTER)
        }
    }

    fun excludeUsbKeyByScanCode(keCode: Int, scanCode: Int): Boolean {
        val excludeKeyScanCode = excludeSparseArray[keCode]
        return excludeKeyScanCode != scanCode
    }
}
