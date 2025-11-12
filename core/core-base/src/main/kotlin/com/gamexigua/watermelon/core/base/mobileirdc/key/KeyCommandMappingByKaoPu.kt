package com.gamexigua.watermelon.core.base.mobileirdc.key

import android.util.SparseArray

/**
 * 左边是布卡云，右边是靠谱云
 */
object KeyCommandMappingByKaoPu {

    val keyCommand = object : SparseArray<Int>() {
        init {
            // 左shift
            put(160, 0xA0)

            // 右shift
            put(161, 0xA1)

            // 左 Ctrl
            put(162, 0xA2)

            // 右 Ctrl
            put(163, 0xA3)

            // 左 Alt
            put(164, 0xA4)

            // 右 Alt
            put(165, 0xA5)
        }
    }

    val keyCommand_spanCode_to_KeyCode = object : SparseArray<Int>() {
        init {
            put(-2, 91)
            put(1, 27)      //  esc
            put(2, 49)      //  1
            put(3, 50)      //  2
            put(4, 51)      //  3
            put(5, 52)      //  4
            put(6, 53)
            put(7, 54)
            put(8, 55)
            put(9, 56)
            put(10, 57)
            put(11, 48)
            put(12, 189)
            put(13, 187)
            put(14, 8)
            put(15, 9)

            put(16, 81)
            put(17, 87)
            put(18, 69)
            put(19, 82)

            put(20, 84)
            put(21, 89)
            put(22, 85)
            put(23, 73)
            put(24, 79)
            put(25, 80)

            put(26, 219)
            put(27, 221)
            put(28, 13)
            put(29, 17)

            // asdfghjkl;
            put(30, 65)
            put(31, 83)
            put(32, 68)
            put(33, 70)
            put(34, 71)
            put(35, 72)
            put(36, 74)
            put(37, 75)
            put(38, 76)
            put(39, 186)

            put(40, 222)
            put(41, 192)
            put(42, 16)
            put(43, 220)

            put(44, 90)
            put(45, 88)
            put(46, 67)
            put(47, 86)
            put(48, 66)
            put(49, 78)
            put(50, 77)

            put(51, 188)
            put(52, 190)
            put(53, 191)

            put(56, 18)
            put(57, 32)
            put(58, 20)

            put(59, 112)
            put(60, 113)
            put(61, 114)
            put(62, 115)
            put(63, 116)
            put(64, 117)
            put(65, 118)
            put(66, 119)
            put(67, 120)
            put(68, 121)
            put(87, 122)
            put(88, 123)

            put(93, 18)   //ALT

            put(102, 36)
            put(103, 38)
            put(104, 33)
            put(105, 37)
            put(106, 39)
            put(107, 35)
            put(108, 40)
            put(109, 34)
            put(110, 45)
            put(111, 46)

            put(220, 106)
            put(221, 111)
            put(222, 107)
            put(223, 109)
            put(224, 110)
            put(225, 13)

            put(300, 96)
            put(301, 97)
            put(302, 98)
            put(303, 99)
            put(304, 100)
            put(305, 101)
            put(306, 102)
            put(307, 103)
            put(308, 104)
            put(309, 105)

            put(310, 188)
            put(311, 190)
            put(320, 16)
            put(321, 18)
            put(322, 17)
        }
    }

    val rockerKeyCommand = object : SparseArray<Int>() {
        init {
            put(KeyCommandCode.COMMAND_UP, 38)
            put(KeyCommandCode.COMMAND_DOWN, 40)
            put(KeyCommandCode.COMMAND_LEFT, 37)
            put(KeyCommandCode.COMMAND_RIGHT, 39)

            put(KeyCommandCode.COMMAND_W, 87)
            put(KeyCommandCode.COMMAND_D, 68)
            put(KeyCommandCode.COMMAND_A, 65)
            put(KeyCommandCode.COMMAND_S, 83)
        }
    }
}
