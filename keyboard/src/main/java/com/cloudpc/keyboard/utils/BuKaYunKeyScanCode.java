package com.cloudpc.keyboard.utils;


/**
 * 布卡云keyCode
 */
public class BuKaYunKeyScanCode {
    public final static int MOUSE_LEFT = -10;
    public final static int MOUSE_RIGHT = -20;

    public final static int MOUSE_MIDDLE = -11;
    public final static int MOUSE_SCROLL_UP = -30;
    public final static int MOUSE_SCROLL_DOWN = -31;

    public final static int keyboard_win_left = -2;

    public final static int keyboard_1 = 2;
    public final static int keyboard_2 = 3;
    public final static int keyboard_3 = 4;
    public final static int keyboard_4 = 5;
    public final static int keyboard_5 = 6;
    public final static int keyboard_6 = 7;
    public final static int keyboard_7 = 8;
    public final static int keyboard_8 = 9;
    public final static int keyboard_9 = 10;
    public final static int keyboard_0 = 11;

    public final static int keyboard_F1 = 59;
    public final static int keyboard_F2 = 60;
    public final static int keyboard_F3 = 61;
    public final static int keyboard_F4 = 62;
    public final static int keyboard_F5 = 63;
    public final static int keyboard_F6 = 64;
    public final static int keyboard_F7 = 65;
    public final static int keyboard_F8 = 66;
    public final static int keyboard_F9 = 67;
    public final static int keyboard_F10 = 68;
    public final static int keyboard_F11 = 87;
    public final static int keyboard_F12 = 88;

    public final static int keyboard_q = 16;
    public final static int keyboard_w = 17;
    public final static int keyboard_e = 18;
    public final static int keyboard_r = 19;
    public final static int keyboard_t = 20;
    public final static int keyboard_y = 21;
    public final static int keyboard_u = 22;
    public final static int keyboard_i = 23;
    public final static int keyboard_o = 24;
    public final static int keyboard_p = 25;
    public final static int keyboard_Enter = 28;

    public final static int keyboard_a = 30;
    public final static int keyboard_s = 31;
    public final static int keyboard_d = 32;
    public final static int keyboard_f = 33;
    public final static int keyboard_g = 34;
    public final static int keyboard_h = 35;
    public final static int keyboard_j = 36;
    public final static int keyboard_k = 37;
    public final static int keyboard_l = 38;

    public final static int keyboard_z = 44;
    public final static int keyboard_x = 45;
    public final static int keyboard_c = 46;
    public final static int keyboard_v = 47;
    public final static int keyboard_b = 48;
    public final static int keyboard_n = 49;
    public final static int keyboard_m = 50;

    public final static int keyboard_Esc = 1;
    public final static int keyboard_Ins = 110;
    // 这个是 ins 左边的
    public final static int keyboard_Delete = 111;
    // 这个是ins下面的
    public final static int keyboard_Delete2 = 112;
    public final static int keyboard_Home = 102;
    public final static int keyboard_PgUp = 104;
    public final static int keyboard_PgDn = 109;
    public final static int keyboard_End = 107;

    public final static int keyboard_Tab = 15;
    public final static int keyboard_CapsLock = 58;
    public final static int keyboard_Shift_left = 42;
    public final static int keyboard_Ctrl_left = 29;
    public final static int keyboard_Alt = 56;
    // public final static int keyboard_win = 56;
    public final static int keyboard_Space = 57;

    public final static int keyboard_top = 103;
    public final static int keyboard_bottom = 108;
    public final static int keyboard_Left = 105;
    public final static int keyboard_right = 106;

    public final static int command_num_multiply = 220;
    public final static int command_num_divide = 221;
    // ???
    public final static int special_equals = 222;
    public final static int special_minus = 223;
    public final static int keyboard_point_num = 224;
    public final static int keyboard_enter_num = 225;

    public final static int keyboard_0_num = 300;
    public final static int keyboard_1_num = 301;
    public final static int keyboard_2_num = 302;
    public final static int keyboard_3_num = 303;
    public final static int keyboard_4_num = 304;
    public final static int keyboard_5_num = 305;
    public final static int keyboard_6_num = 306;
    public final static int keyboard_7_num = 307;
    public final static int keyboard_8_num = 308;
    public final static int keyboard_9_num = 309;

    // `
    public final static int keyboard_special_1 = 41;
    // -
    public final static int keyboard_special_2 = 12;
    // =
    public final static int keyboard_special_3 = 13;
    // [
    public final static int keyboard_special_4 = 26;
    // ]
    public final static int keyboard_special_5 = 27;
    // \
    public final static int keyboard_special_6 = 43;
    // ;
    public final static int keyboard_special_7 = 39;
    // '
    public final static int keyboard_special_8 = 40;
    // ,
    public final static int keyboard_special_9 = 310;
    // .
    public final static int keyboard_special_10 = 311;
    // \
    public final static int keyboard_special_11 = 312;

    public final static int keyboard_shift_right = 320;
    public final static int keyboard_alt_right = 321;
    public final static int keyboard_ctrl_right = 322;

    // 是否是鼠标按键
    public static boolean isMouse(int scanCode) {
        return scanCode == MOUSE_LEFT ||
                scanCode == MOUSE_RIGHT ||
                scanCode == MOUSE_MIDDLE ||
                scanCode == MOUSE_SCROLL_UP ||
                scanCode == MOUSE_SCROLL_DOWN;

    }

    // 是否是数字按键
    public static boolean isNumber(int scanCode) {
        return scanCode == keyboard_1 ||
                scanCode == keyboard_2 ||
                scanCode == keyboard_3 ||
                scanCode == keyboard_4 ||
                scanCode == keyboard_5 ||
                scanCode == keyboard_6 ||
                scanCode == keyboard_7 ||
                scanCode == keyboard_8 ||
                scanCode == keyboard_9 ||
                scanCode == keyboard_0;
    }

    // 是否是 F1 -> F2 之间的按键
    public static boolean isF1ToF12(int scanCode) {
        return scanCode == keyboard_F1 ||
                scanCode == keyboard_F2 ||
                scanCode == keyboard_F3 ||
                scanCode == keyboard_F4 ||
                scanCode == keyboard_F5 ||
                scanCode == keyboard_F6 ||
                scanCode == keyboard_F7 ||
                scanCode == keyboard_F8 ||
                scanCode == keyboard_F9 ||
                scanCode == keyboard_F10 ||
                scanCode == keyboard_F11 ||
                scanCode == keyboard_F12;
    }

    // 是否是字母
    public static boolean isLetter(int scanCode) {
        return scanCode == keyboard_q ||
                scanCode == keyboard_w ||
                scanCode == keyboard_e ||
                scanCode == keyboard_r ||
                scanCode == keyboard_t ||
                scanCode == keyboard_y ||
                scanCode == keyboard_u ||
                scanCode == keyboard_i ||
                scanCode == keyboard_o ||
                scanCode == keyboard_p ||

                scanCode == keyboard_a ||
                scanCode == keyboard_s ||
                scanCode == keyboard_d ||
                scanCode == keyboard_f ||
                scanCode == keyboard_g ||
                scanCode == keyboard_h ||
                scanCode == keyboard_j ||
                scanCode == keyboard_k ||
                scanCode == keyboard_l ||

                scanCode == keyboard_z ||
                scanCode == keyboard_x ||
                scanCode == keyboard_c ||
                scanCode == keyboard_v ||
                scanCode == keyboard_b ||
                scanCode == keyboard_n ||
                scanCode == keyboard_m;
    }
}
