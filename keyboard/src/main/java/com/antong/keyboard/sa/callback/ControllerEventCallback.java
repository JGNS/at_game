package com.antong.keyboard.sa.callback;

import com.google.gson.JsonObject;

public interface ControllerEventCallback {

    /**
     * 获取默认键盘数据
     */
    void getDefaultKeyboardData();

    /**
     * 获取键盘数据
     */
    void getKeyboardData();

    /**
     * 获取默认手柄数据
     */
    void getDefaultGamepadData();

    /**
     * 获取手柄数据
     */
    void getGamepadData();

    /**
     * 更新键盘数据
     */
    void updateKeyboardData(JsonObject data);
}
