package com.antong.keyboard.sa.utils;

import android.util.Log;


public class TimeUtils {
    public static void measureExecutionTime(Runnable task) {
        long startTime = System.currentTimeMillis();
        task.run();
        long endTime = System.currentTimeMillis();
        Log.e("TimeUtils", "执行耗时: " + (endTime - startTime) + " 毫秒");

        // 打印调用栈
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        Log.e("TimeUtils", "调用栈:");
        for (StackTraceElement element : stackTraceElements) {
            Log.e("TimeUtils", element.toString());
        }
    }
}
