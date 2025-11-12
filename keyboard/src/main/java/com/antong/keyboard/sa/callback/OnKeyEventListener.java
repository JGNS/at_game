package com.antong.keyboard.sa.callback;

import com.antong.keyboard.sa.KeyInfo;

public interface OnKeyEventListener {
    //     fun onButtonPress(keyInfo: KeyInfo, press: Boolean)
    void onButtonPress(KeyInfo keyInfo, Boolean press);
}
