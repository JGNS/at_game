package com.antong.keyboard.sa.callback;

import com.antong.keyboard.sa.model.Direction;

public interface OnShakeListener {
    // 开始
    void onStart();

    /**
     * 摇动方向
     *
     * @param direction 方向
     */
    void direction(Direction direction);

    // 结束
    void onFinish();
}
