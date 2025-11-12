package com.cloudpc.keyboard.utils;


import android.text.TextUtils;

import java.util.HashMap;

public class KeyboardContentFactory {
    private static final HashMap<Integer, String> mButtonContentMap = new HashMap<>();

    static {
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_1, "1");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_2, "2");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_3, "3");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_4, "4");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_5, "5");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_6, "6");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_7, "7");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_8, "8");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_9, "9");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_0, "0");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F1, "F1");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F2, "F2");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F3, "F3");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F4, "F4");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F5, "F5");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F6, "F6");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F7, "F7");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F8, "F8");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F9, "F9");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F10, "F10");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F11, "F11");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_F12, "F12");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_q, "Q");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_w, "W");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_e, "E");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_r, "R");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_t, "T");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_y, "Y");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_u, "U");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_i, "I");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_o, "O");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_p, "P");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_a, "A");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_s, "S");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_d, "D");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_f, "F");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_g, "G");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_h, "H");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_j, "J");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_k, "K");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_l, "L");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_z, "Z");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_x, "X");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_c, "C");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_v, "V");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_b, "B");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_n, "N");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_m, "M");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Esc, "Esc");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Tab, "Tab");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_CapsLock, "Caps");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Enter, "Enter");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Shift_left, "Shift");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Ctrl_left, "Ctrl");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Alt, "Alt");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Space, "Space");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Delete, "Delete");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Delete2, "Del");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_top, "↑");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_bottom, "↓");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Left, "←");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_right, "→");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_1, "`");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_2, "-");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_3, "=");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_4, "[");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_5, "]");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_6, "\\");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_7, ";");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_8, "'");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_9, ",");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_10, ".");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_special_11, "/");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_1_num, "1");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_2_num, "2");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_3_num, "3");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_4_num, "4");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_5_num, "5");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_6_num, "6");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_7_num, "7");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_8_num, "8");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_9_num, "9");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_0_num, "0");

        mButtonContentMap.put(BuKaYunKeyScanCode.command_num_multiply, "+");
        mButtonContentMap.put(BuKaYunKeyScanCode.command_num_divide, "-");
        mButtonContentMap.put(BuKaYunKeyScanCode.special_equals, "*");
        mButtonContentMap.put(BuKaYunKeyScanCode.special_minus, "/");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_point_num, ".");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_enter_num, "Enter");


        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Ins, "Ins");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_PgUp, "PgUp");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_PgDn, "PaDn");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_Home, "Home");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_End, "End");

        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_win_left, "Win");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_alt_right, "Alt");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_shift_right, "Shift");
        mButtonContentMap.put(BuKaYunKeyScanCode.keyboard_ctrl_right, "Ctrl");
    }

    public static String getTencentContent(int scanCode) {
        String content = mButtonContentMap.get(scanCode);
        if (TextUtils.isEmpty(content)) {
            return "";
        }
        return content;
    }
}
