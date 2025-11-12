package com.gamexigua.watermelon.core.base.utils;

import android.app.Activity;

import me.jessyan.autosize.utils.ScreenUtils;

public class UtilsBridge {
    static boolean isSamsung() {
        return RomUtils.isSamsung();
    }

    static boolean isSpace(final String s) {
        return StringUtils.isSpace(s);
    }

    static String bytes2HexString(final byte[] bytes) {
        return ConvertUtils.bytes2HexString(bytes);
    }

    static byte[] base64Encode(final byte[] input) {
        return EncodeUtils.base64Encode(input);
    }

    static byte[] base64Decode(final byte[] input) {
        return EncodeUtils.base64Decode(input);
    }

    static byte[] hexString2Bytes(String hexString) {
        return ConvertUtils.hexString2Bytes(hexString);
    }

    static int[] getScreenSize(Activity activity) {
        return ScreenUtils.getScreenSize(activity);
    }
}
