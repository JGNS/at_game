package com.antong.keyboard.textkeyboard;

import android.content.Context;

import androidx.annotation.IntegerRes;

public class DLKeyboardUtil {

    private static Context context;

    static volatile DLKeyboardUtil defaultInstance;

    public static DLKeyboardUtil getDefault() {
        DLKeyboardUtil instance = defaultInstance;
        if (instance == null) {
            synchronized (DLKeyboardUtil.class) {
                instance = DLKeyboardUtil.defaultInstance;
                if (instance == null) {
                    instance = DLKeyboardUtil.defaultInstance = new DLKeyboardUtil();
                }
            }
        }
        return instance;
    }

    public void init(Context context) {
        this.context = context;
    }

    public Integer getInteger(@IntegerRes int id) {
        return context.getResources().getInteger(id);
    }
}
