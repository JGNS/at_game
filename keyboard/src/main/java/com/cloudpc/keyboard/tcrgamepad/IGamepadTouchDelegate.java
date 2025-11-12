package com.cloudpc.keyboard.tcrgamepad;

import android.view.MotionEvent;
import android.view.View;

public interface IGamepadTouchDelegate {
    boolean onTouch(View view, MotionEvent motionEvent);
}