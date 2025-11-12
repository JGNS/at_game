package com.antong.keyboard.textkeyboard;

import com.antong.keyboard.Keyboard;

public interface DLKeyboardListener {

    void onKeyDown(Keyboard keyboard, int keyCode);

    void onKeyUp(int keyCode);
}
