package com.cloudpc.tcrgui.keyboard;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.gamexigua.watermelon.keyboard.R;
import com.cloudpc.tcrgui.internal.keyboard.KeyboardViewImpl;

public class KeyboardView extends LinearLayout implements IKeyboardListener {

    public static final int KEYCODE_GAME = 9003;
    private KeyboardViewImpl mKeyboardViewImpl;
    private IKeyboardListener mListener;

    public KeyboardView(Context context) {
        this(context, null);
    }

    public KeyboardView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public KeyboardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }


    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.keyboard, this);
        KeyboardViewImpl keyboardViewImpl = (KeyboardViewImpl) findViewById(R.id.keyboard);
        this.mKeyboardViewImpl = keyboardViewImpl;
        keyboardViewImpl.setOnKeyboardListener(this);
    }

    public void resetKeyboard() {
        KeyboardViewImpl keyboardViewImpl = this.mKeyboardViewImpl;
        keyboardViewImpl.mIsCap = false;
        keyboardViewImpl.setKeyboard(keyboardViewImpl.mEnglishKeyboard);
    }

    @Override
    public void onKey(int i, boolean z, boolean z2) {
        // TODO: 待实现
        if (i == 9006) {
            // tcrSession.getKeyboard().onKeyboard(17, z);
            //            this.mSession.getKeyboard().onKeyboard(32, z);
        } else {
//            if (z2) {
//                tcrSession.getKeyboard().onKeyboard(16, z);
//            }
//            this.mSession.getKeyboard().onKeyboard(i, z);
        }

//        TcrSession tcrSession = this.mSession;
//        if (tcrSession == null) {
//            LogUtils.w(TAG, "onKey() Session=null");
//        } else if (i == 9006) {
//            tcrSession.getKeyboard().onKeyboard(17, z);
//            this.mSession.getKeyboard().onKeyboard(32, z);
//        } else {
//            if (z2) {
//                tcrSession.getKeyboard().onKeyboard(16, z);
//            }
//            this.mSession.getKeyboard().onKeyboard(i, z);
//        }
    }
}
