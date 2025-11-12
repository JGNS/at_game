package com.gamexigua.watermelon.control.key;

public interface Key {
    int getKeyCode(String key);

    /**
     * 针对特殊的,比如 shift 需要区分左右的
     */
    int getSpecialKeyCode(String key, boolean isLeft);

    int getKeyCode(int key);
}
