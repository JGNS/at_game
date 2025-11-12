package com.gamexigua.watermelon.core.base.utils.keyboard

import android.util.SparseArray
import android.view.KeyEvent

object USBKeyBoardMapping {

    val kaopuyunKeyCommand: SparseArray<Int> = object : SparseArray<Int>() {
        init {
            put(KeyEvent.KEYCODE_0, 48)
            put(KeyEvent.KEYCODE_1, 49)
            put(KeyEvent.KEYCODE_2, 50)
            put(KeyEvent.KEYCODE_3, 51)
            put(KeyEvent.KEYCODE_4, 52)
            put(KeyEvent.KEYCODE_5, 53)
            put(KeyEvent.KEYCODE_6, 54)
            put(KeyEvent.KEYCODE_7, 55)
            put(KeyEvent.KEYCODE_8, 56)
            put(KeyEvent.KEYCODE_9, 57)

            put(KeyEvent.KEYCODE_DPAD_UP, 38)
            put(KeyEvent.KEYCODE_DPAD_DOWN, 40)
            put(KeyEvent.KEYCODE_DPAD_LEFT, 37)
            put(KeyEvent.KEYCODE_DPAD_RIGHT, 39)

            put(KeyEvent.KEYCODE_F1, 112)
            put(KeyEvent.KEYCODE_F2, 113)
            put(KeyEvent.KEYCODE_F3, 114)
            put(KeyEvent.KEYCODE_F4, 115)
            put(KeyEvent.KEYCODE_F5, 116)
            put(KeyEvent.KEYCODE_F6, 117)
            put(KeyEvent.KEYCODE_F7, 118)
            put(KeyEvent.KEYCODE_F8, 119)
            put(KeyEvent.KEYCODE_F9, 120)
            put(KeyEvent.KEYCODE_F10, 121)
            put(KeyEvent.KEYCODE_F11, 122)
            put(KeyEvent.KEYCODE_F12, 123)

            put(KeyEvent.KEYCODE_A, 65)
            put(KeyEvent.KEYCODE_B, 66)
            put(KeyEvent.KEYCODE_C, 67)
            put(KeyEvent.KEYCODE_D, 68)
            put(KeyEvent.KEYCODE_E, 69)
            put(KeyEvent.KEYCODE_F, 70)
            put(KeyEvent.KEYCODE_G, 71)
            put(KeyEvent.KEYCODE_H, 72)
            put(KeyEvent.KEYCODE_I, 73)
            put(KeyEvent.KEYCODE_J, 74)
            put(KeyEvent.KEYCODE_K, 75)
            put(KeyEvent.KEYCODE_L, 76)
            put(KeyEvent.KEYCODE_M, 77)
            put(KeyEvent.KEYCODE_N, 78)
            put(KeyEvent.KEYCODE_O, 79)
            put(KeyEvent.KEYCODE_P, 80)
            put(KeyEvent.KEYCODE_Q, 81)
            put(KeyEvent.KEYCODE_R, 82)
            put(KeyEvent.KEYCODE_S, 83)
            put(KeyEvent.KEYCODE_T, 84)
            put(KeyEvent.KEYCODE_U, 85)
            put(KeyEvent.KEYCODE_V, 86)
            put(KeyEvent.KEYCODE_W, 87)
            put(KeyEvent.KEYCODE_X, 88)
            put(KeyEvent.KEYCODE_Y, 89)
            put(KeyEvent.KEYCODE_Z, 90)

            put(KeyEvent.KEYCODE_ESCAPE, 27)
            put(KeyEvent.KEYCODE_TAB, 9)
            put(KeyEvent.KEYCODE_SHIFT_LEFT, 16)
            put(KeyEvent.KEYCODE_SHIFT_RIGHT, 19)
            put(KeyEvent.KEYCODE_CAPS_LOCK, 20)
            put(KeyEvent.KEYCODE_CTRL_LEFT, 17)
            put(KeyEvent.KEYCODE_CTRL_RIGHT, 18)
            put(KeyEvent.KEYCODE_ALT_LEFT, 93)
            put(KeyEvent.KEYCODE_ALT_RIGHT, 94)

            put(KeyEvent.KEYCODE_COMMA, 188)           // ,
            put(KeyEvent.KEYCODE_PERIOD, 190)           // .

            put(KeyEvent.KEYCODE_ENTER, 13)
            put(KeyEvent.KEYCODE_NUMPAD_ENTER, 13)
            put(KeyEvent.KEYCODE_DEL, 8)
            put(KeyEvent.KEYCODE_GRAVE, 192)           // `
            put(KeyEvent.KEYCODE_MINUS, 189)           // -
            put(KeyEvent.KEYCODE_EQUALS, 187)           // =
            put(KeyEvent.KEYCODE_LEFT_BRACKET, 219)           // [
            put(KeyEvent.KEYCODE_RIGHT_BRACKET, 221)           // ]
            put(KeyEvent.KEYCODE_BACKSLASH, 220)           // \
            put(KeyEvent.KEYCODE_SEMICOLON, 186)           // ;
            put(KeyEvent.KEYCODE_APOSTROPHE, 222)           // '
            put(KeyEvent.KEYCODE_SLASH, 191)           // /

            put(KeyEvent.KEYCODE_INSERT, 45)
            put(KeyEvent.KEYCODE_MOVE_HOME, 36)
            put(KeyEvent.KEYCODE_MOVE_END, 35)
            put(KeyEvent.KEYCODE_PAGE_UP, 33)
            put(KeyEvent.KEYCODE_PAGE_DOWN, 34)
            put(KeyEvent.KEYCODE_FORWARD_DEL, 46)

            put(KeyEvent.KEYCODE_SCROLL_LOCK, 145)
            put(KeyEvent.KEYCODE_BREAK, 19)

            put(KeyEvent.KEYCODE_NUM_LOCK, 12)

            put(KeyEvent.KEYCODE_NUMPAD_0, 96)
            put(KeyEvent.KEYCODE_NUMPAD_1, 97)
            put(KeyEvent.KEYCODE_NUMPAD_2, 98)
            put(KeyEvent.KEYCODE_NUMPAD_3, 99)
            put(KeyEvent.KEYCODE_NUMPAD_4, 100)
            put(KeyEvent.KEYCODE_NUMPAD_5, 101)
            put(KeyEvent.KEYCODE_NUMPAD_6, 102)
            put(KeyEvent.KEYCODE_NUMPAD_7, 103)
            put(KeyEvent.KEYCODE_NUMPAD_8, 104)
            put(KeyEvent.KEYCODE_NUMPAD_9, 105)

            put(KeyEvent.KEYCODE_NUMPAD_DOT, 110)

            put(KeyEvent.KEYCODE_ENTER, 13)
            put(KeyEvent.KEYCODE_NUMPAD_ADD, 107)
            put(KeyEvent.KEYCODE_NUMPAD_SUBTRACT, 109)
            put(KeyEvent.KEYCODE_NUMPAD_DIVIDE, 111)

            /**
             * 数字键盘的 *
             */
            put(KeyEvent.KEYCODE_NUMPAD_MULTIPLY, 106)
            put(KeyEvent.KEYCODE_SPACE, 32)
        }
    }
}