package com.antong.keyboard.sa.callback;

public interface OnAngleChangeListener {
    // 开始
    void onStart();

    /**
     * 摇杆角度变化
     *
     * @param angle 角度[0,360)
     */
    void angle(Float angle);

    // 结束
    void onFinish();
}
