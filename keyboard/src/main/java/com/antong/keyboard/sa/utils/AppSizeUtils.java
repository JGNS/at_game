package com.antong.keyboard.sa.utils;

import android.content.Context;

public class AppSizeUtils {
    public static final int designWidth = 667;
    public static final int designHeight = 375;

    public static int navigationBarHeight = 0;

    private static int screenWidth = 0;
    private static int screenHeight = 0;

    public static void initScreen(Context context) {
        screenWidth = ScreenUtils.getScreenWidth(context);
        screenHeight = ScreenUtils.getScreenHeight(context);
    }

//    private static final int screenWidth = ScreenUtils.getScreenWidth();
//    private static final int screenHeight = ScreenUtils.getScreenHeight();

    // left ：667 -> result:ScreenWidth
    public static float convertLeftSize(int left) {
        int width = Math.max(screenWidth, screenHeight) - navigationBarHeight;
        float multiple = width / (float) designWidth;
        float marginLeft = left * multiple;
        return marginLeft;
    }

    // left：ScreenWidth -> result:667
    public static int reconvertLeftSize(int left) {
        int width = Math.max(screenWidth, screenHeight) - navigationBarHeight;
        float multiple = width / (float) designWidth;
        return (int) (left / multiple);
    }

    // left ：375 -> result:ScreenHeight
    public static float convertTopSize(int top) {
        int height = Math.min(screenWidth, screenHeight);
        float multiple = height / (float) designHeight;
        return top * multiple;
    }

    // left：ScreenHeight -> result:375
    public static int reconvertTopSize(int top) {
        int height = Math.min(screenWidth, screenHeight);
        float multiple = height / (float) designHeight;
        return (int) (top / multiple);
    }
}
