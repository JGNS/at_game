package com.antong.keyboard.sa.callback;

import com.antong.keyboard.sa.KeyInfo;
import com.antong.keyboard.sa.model.Direction;

public interface OnRockerOperationListener {
    void onRockerMove(KeyInfo keyInfo, float moveX, float moveY);

    void onRockerDirection(KeyInfo keyInfo, Direction direction);
}
