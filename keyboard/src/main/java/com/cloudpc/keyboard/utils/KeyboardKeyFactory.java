package com.cloudpc.keyboard.utils;


import android.text.TextUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class KeyboardKeyFactory {
    public static final HashMap<Integer, String> mButtonKeyMap = new HashMap<>();

    static {
        mButtonKeyMap.put(BuKaYunKeyScanCode.MOUSE_LEFT, "mouse_left");
        mButtonKeyMap.put(BuKaYunKeyScanCode.MOUSE_RIGHT, "mouse_right");
        mButtonKeyMap.put(BuKaYunKeyScanCode.MOUSE_MIDDLE, "mouse_middle");
        mButtonKeyMap.put(BuKaYunKeyScanCode.MOUSE_SCROLL_UP, "mouse_scroll_up");
        mButtonKeyMap.put(BuKaYunKeyScanCode.MOUSE_SCROLL_DOWN, "mouse_scroll_down");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_1, "keyboard_1");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_2, "keyboard_2");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_3, "keyboard_3");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_4, "keyboard_4");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_5, "keyboard_5");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_6, "keyboard_6");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_7, "keyboard_7");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_8, "keyboard_8");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_9, "keyboard_9");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_0, "keyboard_0");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F1, "keyboard_F1");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F2, "keyboard_F2");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F3, "keyboard_F3");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F4, "keyboard_F4");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F5, "keyboard_F5");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F6, "keyboard_F6");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F7, "keyboard_F7");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F8, "keyboard_F8");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F9, "keyboard_F9");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F10, "keyboard_F10");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F11, "keyboard_F11");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_F12, "keyboard_F12");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_q, "keyboard_q");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_w, "keyboard_w");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_e, "keyboard_e");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_r, "keyboard_r");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_t, "keyboard_t");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_y, "keyboard_y");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_u, "keyboard_u");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_i, "keyboard_i");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_o, "keyboard_o");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_p, "keyboard_p");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_a, "keyboard_a");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_s, "keyboard_s");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_d, "keyboard_d");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_f, "keyboard_f");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_g, "keyboard_g");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_h, "keyboard_h");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_j, "keyboard_j");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_k, "keyboard_k");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_l, "keyboard_l");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_z, "keyboard_z");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_x, "keyboard_x");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_c, "keyboard_c");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_v, "keyboard_v");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_b, "keyboard_b");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_n, "keyboard_n");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_m, "keyboard_m");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Esc, "keyboard_Esc");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Tab, "keyboard_Tab");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_CapsLock, "keyboard_CapsLock");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Shift_left, "keyboard_Shift");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Ctrl_left, "keyboard_Ctrl");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Alt, "keyboard_Alt");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Space, "keyboard_Space");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Delete, "keyboard_Delete");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Delete2, "keyboard_Del");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Enter, "keyboard_Enter");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_top, "keyboard_↑");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_bottom, "keyboard_↓");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Left, "keyboard_←");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_right, "keyboard_→");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_1, "keyboard_`");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_2, "keyboard_-");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_3, "keyboard_=");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_4, "keyboard_[");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_5, "keyboard_]");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_6, "keyboard_\\");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_7, "keyboard_;");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_8, "keyboard_'");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_9, "keyboard_,");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_10, "keyboard_.");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_special_11, "keyboard_/");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_0_num, "keyboard_0_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_1_num, "keyboard_1_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_2_num, "keyboard_2_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_3_num, "keyboard_3_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_4_num, "keyboard_4_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_5_num, "keyboard_5_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_6_num, "keyboard_6_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_7_num, "keyboard_7_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_8_num, "keyboard_8_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_9_num, "keyboard_9_num");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_point_num, "keyboard_._num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_enter_num, "keyboard_Enter_num");

        mButtonKeyMap.put(BuKaYunKeyScanCode.command_num_multiply, "keyboard_+_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.command_num_divide, "keyboard_-_num");
        mButtonKeyMap.put(BuKaYunKeyScanCode.special_equals, "keyboard_*_number");
        mButtonKeyMap.put(BuKaYunKeyScanCode.special_minus, "keyboard_/_num");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Ins, "keyboard_Ins");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_PgUp, "keyboard_PgUp");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_PgDn, "keyboard_PaDn");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_Home, "keyboard_Home");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_End, "keyboard_End");

        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_shift_right, "keyboard_Shift_R");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_alt_right, "keyboard_Alt_R");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_ctrl_right, "keyboard_Ctrl_R");
        mButtonKeyMap.put(BuKaYunKeyScanCode.keyboard_win_left, "keyboard_Win");
    }

    public static String getTencentKey(int scanCode) {
        String key = mButtonKeyMap.get(scanCode);
        if (TextUtils.isEmpty(key)) {
            return "";
        }
        return key;
    }

    public static Integer getBukayunKey(String key) {
        for (Map.Entry<Integer, String> entry : mButtonKeyMap.entrySet()) {
            if (Objects.equals(key, entry.getValue())) {
                return entry.getKey();
            }
        }
        return 0;
    }
}
