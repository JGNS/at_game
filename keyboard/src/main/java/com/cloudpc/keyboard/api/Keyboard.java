package com.cloudpc.keyboard.api;

public interface Keyboard {

    void onKeyboard(int key, boolean isDown);

    void onKeyboard(int key, boolean isDown, boolean isLeft);

    void resetKeyboardCapsLock();

    void resetKeyboard();
}
