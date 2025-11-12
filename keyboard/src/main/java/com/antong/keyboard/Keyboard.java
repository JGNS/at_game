package com.antong.keyboard;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.IntegerRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

import com.antong.keyboard.textkeyboard.DLKeyboardListener;
import com.antong.keyboard.textkeyboard.DLKeyboardUtil;
import com.gamexigua.watermelon.keyboard.R;

import java.util.Arrays;
import java.util.List;


public class Keyboard extends AppCompatTextView {
    private static final String TAG = "DLKeyboardView";

    private int keyboardCode;
    private DLKeyboardListener mDLKeyboardListener;

    public Keyboard(@NonNull Context context) {
        this(context, null);
    }

    public Keyboard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public Keyboard(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.DLKeyboard, defStyleAttr, 0);
        keyboardCode = typedArray.getInt(R.styleable.DLKeyboard_dl_keyboard_code, 0);

        if (keyboardCode == 0 && getText().toString().length() == 1) {
            keyboardCode = getText().toString().getBytes()[0];
        }

        typedArray.recycle();
    }

    private boolean a() {
        List<Integer> integers = Arrays.asList(
                getInteger(R.integer.key_capital),
                getInteger(R.integer.key_win),
                getInteger(R.integer.key_symbol),
                getInteger(R.integer.key_win_back),
                getInteger(R.integer.key_symbol_return),
                getInteger(R.integer.key_upturning),
                getInteger(R.integer.key_page_down),
                getInteger(R.integer.key_page_down));

        return integers.contains(this.keyboardCode);
    }

    public int getCode() {
        return this.keyboardCode;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (a()) {
            return super.onTouchEvent(event);
        }

        int action = event.getAction();
        if (action != MotionEvent.ACTION_CANCEL) {
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    setPressed(true);
                    if (mDLKeyboardListener != null) {
                        mDLKeyboardListener.onKeyDown(this, keyboardCode);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    setPressed(false);
                    if (mDLKeyboardListener != null) {
                        mDLKeyboardListener.onKeyUp(keyboardCode);
                    }
                    break;
            }
        }
        return true;
    }


    public void setListener(DLKeyboardListener keyboardListener) {
        this.mDLKeyboardListener = keyboardListener;
    }

    public void setCode(int keyCode) {
        this.keyboardCode = keyCode;
    }

    private Integer getInteger(@IntegerRes int id) {
        return DLKeyboardUtil.getDefault().getInteger(id);
    }
}
