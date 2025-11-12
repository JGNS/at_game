package com.cloudpc.tcrgui.internal.keyboard;

import android.content.Context;
import android.util.AttributeSet;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.cloudpc.tcrgui.keyboard.IKeyboardListener;
import com.gamexigua.watermelon.keyboard.R;

import java.util.Iterator;
import java.util.List;

public class KeyboardViewImpl extends KeyboardViewInternal implements KeyboardViewInternal.OnKeyboardActionListener {
    public static final String TAG = "KeyboardView";
    public static final int KEYCODE_GAME = 9003;
    public static final int KEYCODE_INPUT_METHOD = 9006;
    public static final int KEYCODE_BACK_INPUT = 9005;
    public static final int KEYCODE_SYMBOL = 9004;
    public static final int KEYCODE_ENGLISH_CAPITAL = 20;
    public Keyboard mEnglishKeyboard;
    public Keyboard mEnglishCapKeyboard;
    public Keyboard mSymbolKeyboard;
    private IKeyboardListener mKeyboardListener;
    private Paint mPaint;
    public boolean mIsCap;

    public KeyboardViewImpl(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public KeyboardViewImpl(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mIsCap = false;
        this.init();
    }

    public KeyboardViewImpl(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mIsCap = false;
        this.init();
    }

    private static int sp2px(Context context, float spValue) {
        float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        return (int) (spValue * fontScale + 0.5F);
    }

    private void init() {
        this.resetKeyboard();
        this.setOnKeyboardActionListener(this);
        this.setEnabled(true);
        this.setPreviewEnabled(false);
        this.setKeyboard(this.mEnglishKeyboard);
    }

    public void resetKeyboard() {
        this.mEnglishKeyboard = new Keyboard(this.getContext(), R.xml.keyboard_en);
        this.mEnglishCapKeyboard = new Keyboard(this.getContext(), R.xml.keyboard_en_cap);
        this.mSymbolKeyboard = new Keyboard(this.getContext(), R.xml.keyboard_symbol);
        this.mIsCap = false;
        this.setKeyboard(this.mEnglishKeyboard);
    }

    public void setOnKeyboardListener(IKeyboardListener listener) {
        this.mKeyboardListener = listener;
    }

    public void swipeRight() {
    }

    public void swipeLeft() {
    }

    public void swipeUp() {
    }

    public void swipeDown() {
    }

    public void onPress(int primaryCode) {
        if (KEYCODE_BACK_INPUT != primaryCode && primaryCode != KEYCODE_SYMBOL) {
            if (this.mKeyboardListener != null) {
                boolean isShifted = this.mCurrentKey != -1 && this.mKeys[this.mCurrentKey].modifier;
                //this.mKeyboardListener.onPress(primaryCode, isShifted);
            }

        }
    }

    public void onRelease(Keyboard.Key key, int primaryCode) {
        if (KEYCODE_BACK_INPUT != primaryCode && primaryCode != KEYCODE_SYMBOL) {
            if (this.mKeyboardListener != null && -1 != primaryCode) {
//                this.mKeyboardListener.onRelease(primaryCode, key.modifier);
            }

        }
    }

    public void onKey(Keyboard.Key key, int primaryCode, int[] keyCodes) {
        switch (primaryCode) {
            case KEYCODE_ENGLISH_CAPITAL:
                this.mIsCap = !this.mIsCap;
                this.setKeyboard(this.mIsCap ? this.mEnglishCapKeyboard : this.mEnglishKeyboard);
                break;
            case KEYCODE_SYMBOL:
                this.setKeyboard(this.mSymbolKeyboard);
                break;
            case KEYCODE_BACK_INPUT:
                this.setKeyboard(this.mIsCap ? this.mEnglishCapKeyboard : this.mEnglishKeyboard);
                break;
            default:
                // this.mKeyboardListener.onKey(primaryCode, key.modifier);
        }

    }

    public void onText(CharSequence text) {
    }

    private void drawKeyBackground(Keyboard.Key key, Canvas canvas) {
        int resid = -1;
        if (key.codes[0] == 37) {
            resid = R.drawable.tcg_kb_left_selector;
        } else if (key.codes[0] == 39) {
            resid = R.drawable.tcg_kb_right_selector;
        } else if (key.codes[0] == KEYCODE_GAME) {
            resid = R.drawable.tcg_kb_game_selector;
        } else if (key.codes[0] == 8) {
            resid = this.mSymbolKeyboard == this.getKeyboard() ? R.drawable.tcg_kb_symbol_backspace_selector : R.drawable.tcg_kb_en_backspace_selector;
        }

        if (resid != -1) {
            Drawable dr = ContextCompat.getDrawable(getContext(), resid);
            if (dr != null) {
                dr.setBounds(key.x, key.y, key.x + key.width, key.y + key.height);
                dr.draw(canvas);
            }
        }

    }

    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mPaint == null) {
            this.mPaint = new Paint();
            this.mPaint.setTextAlign(Paint.Align.CENTER);
            this.mPaint.setTextSize((float) sp2px(this.getContext(), 16.0F));
            this.mPaint.setColor(-1);
        }

        List<Keyboard.Key> keys = this.getKeyboard().getKeys();

        Keyboard.Key key;
        for (Iterator var3 = keys.iterator(); var3.hasNext(); this.drawKeyBackground(key, canvas)) {
            key = (Keyboard.Key) var3.next();
            if (key.label != null && key.label.length() > 1) {
                canvas.drawText(key.label.toString(), (float) ((double) key.x + (double) key.width / 2.0D), (float) ((double) key.y + (double) (key.height * 2) / 3.0D), this.mPaint);
            }
        }

    }
}