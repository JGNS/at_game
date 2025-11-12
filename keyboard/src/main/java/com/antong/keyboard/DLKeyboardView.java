package com.antong.keyboard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.IntegerRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.antong.keyboard.textkeyboard.DLKeyboardListener;
import com.antong.keyboard.textkeyboard.DLKeyboardUtil;
import com.antong.keyboard.textkeyboard.DLKeyboardViewListener;
import com.antong.keyboard.textkeyboard.KeyMapping;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class DLKeyboardView extends FrameLayout implements DLKeyboardListener, View.OnClickListener {

    private static final String TAG = "DLKeyboardView";

    public static final int HIDE_KEYBOARD_CODE = -11111;

    private TextView mPreview;
    private View mViewHideKeyboard;
    private List<Keyboard> mKeyboardList;

    private View keyboardBase;
    private View keyboardSymbol;
    private View keyboardSymbol2;
    private View keyboardWin;
    private View keyboardWin2;

    private Keyboard keyboard_ctrl_l;
    private Keyboard keyboard_ctrl_r;
    private Keyboard keyboard_alt_l;
    private Keyboard keyboard_alt_r;
    private Keyboard keyboard_shift;

    private static final int KEYBOARD_BASE_CODE = 1001;
    private static final int KEYBOARD_SYMBOL_CODE = 1002;
    private static final int KEYBOARD_WIN_CODE = 1003;
    private static final int KEYBOARD_SYMBOL2_CODE = 1004;
    private static final int KEYBOARD_WIN2_CODE = 1005;

    private boolean leftCtrlDown = false;
    private boolean rightCtrlDown = false;
    private boolean leftAltDown = false;
    private boolean rightAltDown = false;

    // 切换中英文
    private boolean switchCN_EN = false;

    private int currentInputType;
    private KeyMapping mKeyMapping;

    private boolean autoClickBlankHide = true;
    private DLKeyboardViewListener mDLKeyboardListener;

    private int[] mPreviewLocation;

    public DLKeyboardView(@NonNull Context context) {
        this(context, null);
    }

    public DLKeyboardView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DLKeyboardView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        LayoutInflater.from(context).inflate(R.layout.dl_view_text_keyboard, (ViewGroup) this, true);
        DLKeyboardUtil.getDefault().init(context);
        mKeyMapping = new KeyMapping();

        mPreview = findViewById(R.id.tv_preview);
        mViewHideKeyboard = findViewById(R.id.view_hide_keyboard);
        isShowOrHideView(mPreview, false);
        initKeyboard();
        initSpecialKey();
        initBaseKeyboard();

        setInputType(KEYBOARD_BASE_CODE);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initKeyboard() {
        if (mKeyboardList == null) {
            mKeyboardList = new ArrayList<>();
        } else {
            mKeyboardList.clear();
        }

        FrameLayout frameLayout = findViewById(R.id.fl_key_root_container);
        frameLayout.setOnTouchListener((v, event) -> true);

        int childCount = frameLayout.getChildCount();
        for (int i = 0; i < childCount; i++) {
            LinearLayout linearLayout = (LinearLayout) frameLayout.getChildAt(i);
            int linearLayoutChildCount = linearLayout.getChildCount();
            for (int childIndex = 0; childIndex < linearLayoutChildCount; childIndex++) {
                LinearLayout linearLayout1 = (LinearLayout) linearLayout.getChildAt(childIndex);
                int linearLayout1ChildCount = linearLayout1.getChildCount();
                for (int childIndex1 = 0; childIndex1 < linearLayout1ChildCount; childIndex1++) {
                    View view = linearLayout1.getChildAt(childIndex1);
                    if (view instanceof Keyboard) {
                        Keyboard keyboard = (Keyboard) view;
                        keyboard.setListener(this);
                        if (keyboard.getCode() >= 97 && keyboard.getCode() <= 122) {
                            this.mKeyboardList.add(keyboard);
                        }
                    }
                }
            }
        }

        setAutoClickBlankHide(autoClickBlankHide);
    }

    // 初始化特殊的key
    private void initSpecialKey() {
        // 特殊按键
        List<Integer> specialKeyList = new ArrayList<>();
        specialKeyList.add(R.id.kb_shift);
        specialKeyList.add(R.id.kb_symbol);
        specialKeyList.add(R.id.kb_win);
        specialKeyList.add(R.id.kb_symbol_next);
        specialKeyList.add(R.id.kb_symbol_return);
        specialKeyList.add(R.id.kb_symbol_2_return);
        specialKeyList.add(R.id.kb_symbol_2_previous);
        specialKeyList.add(R.id.kb_win_next);
        specialKeyList.add(R.id.kb_win_return);
        specialKeyList.add(R.id.kb_win_2_return);
        specialKeyList.add(R.id.kb_win_2_previous);
        specialKeyList.add(R.id.kb_ctrl_l);
        specialKeyList.add(R.id.kb_ctrl_r);
        specialKeyList.add(R.id.kb_alt_l);
        specialKeyList.add(R.id.kb_alt_r);
        specialKeyList.add(R.id.kb_win_2_next);
        specialKeyList.add(R.id.kb_win_previous);
        specialKeyList.add(R.id.kb_symbol_previous);
        specialKeyList.add(R.id.kb_symbol_2_next);

        for (Integer specialKeyId : specialKeyList) {
            findViewById(specialKeyId).setOnClickListener(this);
        }

        this.keyboard_ctrl_l = findViewById(R.id.kb_ctrl_l);
        this.keyboard_ctrl_r = findViewById(R.id.kb_ctrl_r);
        this.keyboard_alt_l = findViewById(R.id.kb_alt_l);
        this.keyboard_alt_r = findViewById(R.id.kb_alt_r);
        this.keyboard_shift = findViewById(R.id.kb_shift);
    }

    /**
     * 外部的几个布局
     */
    private void initBaseKeyboard() {
        this.keyboardBase = findViewById(R.id.ll_keyboard_base);
        this.keyboardSymbol = findViewById(R.id.ll_keyboard_symbol);
        this.keyboardSymbol2 = findViewById(R.id.ll_keyboard_symbol_2);
        this.keyboardWin = findViewById(R.id.ll_keyboard_win);
        this.keyboardWin2 = findViewById(R.id.ll_keyboard_win_2);
    }

    private void setInputType(int inputType) {
        currentInputType = inputType;

        isShowOrHideView(keyboardBase, inputType == KEYBOARD_BASE_CODE);
        isShowOrHideView(keyboardSymbol, inputType == KEYBOARD_SYMBOL_CODE);
        isShowOrHideView(keyboardSymbol2, inputType == KEYBOARD_SYMBOL2_CODE);
        isShowOrHideView(keyboardWin, inputType == KEYBOARD_WIN_CODE);
        isShowOrHideView(keyboardWin2, inputType == KEYBOARD_WIN2_CODE);
    }

    private void isShowOrHideView(View view, boolean isShow) {
        if (view != null) {
            int isVisible = isShow ? View.VISIBLE : View.INVISIBLE;
            view.setVisibility(isVisible);
        }
    }

    @Override
    public void onKeyDown(Keyboard keyboard, int keyCode) {
        if (mKeyMapping.checkKey(keyCode)) {
            if (leftCtrlDown) {
                specialKey(this.keyboard_ctrl_l);
            }

            if (rightCtrlDown) {
                specialKey(this.keyboard_ctrl_r);
            }

            if (leftAltDown) {
                specialKey(this.keyboard_alt_l);
            }

            if (rightAltDown) {
                specialKey(this.keyboard_alt_r);
            }
        }

        showPreView(keyboard, keyCode);
        List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, true);
        sendKeyCode(keyCodeList, true);
    }

    private void showPreView(Keyboard keyboard, int keyCode) {
        if (this.currentInputType == KEYBOARD_WIN_CODE ||
                this.currentInputType == KEYBOARD_WIN2_CODE) {
            return;
        }

        List<Integer> integers = Arrays.asList(
                getInteger(R.integer.key_capital),
                getInteger(R.integer.key_delete),
                getInteger(R.integer.key_spacing),
                getInteger(R.integer.key_confirm),
                -3,
                getInteger(R.integer.key_input),
                getInteger(R.integer.key_language),
                getInteger(R.integer.key_symbol_language),
                getInteger(R.integer.key_symbol_1018),
                getInteger(R.integer.key_symbol),
                getInteger(R.integer.key_line_feed),
                -1008,
                getInteger(R.integer.key_symbol_return),
                getInteger(R.integer.key_win_back),
                getInteger(R.integer.key_win),
                getInteger(R.integer.key_upturning),
                getInteger(R.integer.key_page_down));

        if (!integers.contains(keyCode)) {
            this.mPreview.setText(keyboard.getText().toString());
            showPreView(keyboard);
        }
    }

    private void specialKey(Keyboard keyboard) {
        int keyCode = keyboard.getCode();
        if (keyCode == getInteger(R.integer.key_symbol_3002)) {
            leftCtrlDown ^= true;
            setKeyboardBackground(keyboard, leftCtrlDown);
            List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, leftCtrlDown);
            sendKeyCode(keyCodeList, leftCtrlDown);
        } else if (keyCode == getInteger(R.integer.key_symbol_3003)) {
            rightCtrlDown ^= true;
            setKeyboardBackground(keyboard, rightCtrlDown);
            List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, rightCtrlDown);
            sendKeyCode(keyCodeList, rightCtrlDown);
        } else if (keyCode == getInteger(R.integer.key_symbol_3006)) {
            leftAltDown ^= true;
            setKeyboardBackground(keyboard, leftAltDown);
            List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, leftAltDown);
            sendKeyCode(keyCodeList, leftAltDown);
        } else if (keyCode == getInteger(R.integer.key_symbol_3007)) {
            rightAltDown ^= true;
            setKeyboardBackground(keyboard, rightAltDown);
            List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, rightAltDown);
            sendKeyCode(keyCodeList, rightAltDown);
        }
    }

    private void sendKeyCode(List<Integer> keyCodeList, boolean isPress) {
        for (Integer keyCode : keyCodeList) {
            if (Objects.equals(keyCode, getInteger(R.integer.key_unknow))) {
                continue;
            }
            if (mDLKeyboardListener != null) {
                if (isPress) {
                    mDLKeyboardListener.onKeyDown(keyCode);
                } else {
                    mDLKeyboardListener.onKeyUp(keyCode);
                }
            }
        }
    }

    private void setKeyboardBackground(Keyboard keyboard, boolean isPress) {
        int backgroundResource;
        if (isPress) {
            backgroundResource = R.drawable.dl_key_bg_cancel;
        } else {
            backgroundResource = R.drawable.dl_key_bg;
        }
        keyboard.setBackgroundResource(backgroundResource);
    }

    @Override
    public void onKeyUp(int keyCode) {
        isShowOrHideView(mPreview, false);

        if (keyCode == getInteger(R.integer.key_www_point)) {
            // w 代表 119
            sendKey(119);
            sendKey(119);
            sendKey(119);
            sendKey(getInteger(R.integer.key_symbol_29));
        } else if (keyCode == getInteger(R.integer.key_point_com)) {
            // w 代表 119
            sendKey(getInteger(R.integer.key_symbol_29));
            sendKey(99);
            sendKey(111);
            sendKey(109);
        } else {
            List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, false);
            sendKeyCode(keyCodeList, false);
        }
    }

    @Override
    public void onClick(View v) {
        if (v instanceof Keyboard) {
            Keyboard keyboard = (Keyboard) v;
            int code = keyboard.getCode();

            if (code == getInteger(R.integer.key_capital)) {
                switchCNOrEN();
            } else if (code == getInteger(R.integer.key_symbol)) {
                setInputType(KEYBOARD_SYMBOL_CODE);
            } else if (code == getInteger(R.integer.key_win)) {
                setInputType(KEYBOARD_WIN_CODE);
            } else if (code == getInteger(R.integer.key_upturning)) {
                // 点击了上翻页
                if (this.currentInputType == KEYBOARD_SYMBOL2_CODE) {
                    setInputType(KEYBOARD_SYMBOL_CODE);
                } else if (this.currentInputType == KEYBOARD_WIN2_CODE) {
                    setInputType(KEYBOARD_WIN_CODE);
                }
            } else if (code == getInteger(R.integer.key_page_down)) {
                // 点击了下翻
                if (this.currentInputType == KEYBOARD_SYMBOL_CODE) {
                    setInputType(KEYBOARD_SYMBOL2_CODE);
                } else if (this.currentInputType == KEYBOARD_WIN_CODE) {
                    setInputType(KEYBOARD_WIN2_CODE);
                }
            } else if (code == getInteger(R.integer.key_symbol_return) ||
                    code == getInteger(R.integer.key_win_back)) {
                // 点击了返回
                setInputType(KEYBOARD_BASE_CODE);
            } else if (code == getInteger(R.integer.key_symbol_3002) ||
                    code == getInteger(R.integer.key_symbol_3003) ||
                    code == getInteger(R.integer.key_symbol_3006) ||
                    code == getInteger(R.integer.key_symbol_3007)) {
                specialKey(keyboard);
                if (switchCN_EN) {
                    switchKeyboardTextCase();
                }
            }
        }
    }

    private void showPreView(Keyboard keyboard) {
        int[] keyLocation = new int[2];
        if (this.mPreviewLocation == null) {
            this.mPreviewLocation = new int[2];
            this.mPreview.getLocationOnScreen(this.mPreviewLocation);
        }

        keyboard.getLocationOnScreen(keyLocation);
        int currentPointX = keyLocation[0];
        int width = keyboard.getWidth() / 2;
        int height = keyboard.getHeight();
        int k = dp2px(80.0F) / 2;

        int lastPointX = mPreviewLocation[0];

        int preViewHeight = mPreview.getHeight();
        this.mPreview.setTranslationX(currentPointX + width - k - lastPointX);

        int translationY = keyLocation[1] - preViewHeight - height / 3;
        this.mPreview.setTranslationY(translationY);
        isShowOrHideView(this.mPreview, true);
    }

    // 连续发送按下, 抬起
    private void sendKey(int keyCode) {
        List<Integer> keyCodeList = mKeyMapping.getKeyCodeList(keyCode, true);
        sendKeyCode(keyCodeList, true);
        sendKeyCode(keyCodeList, false);
    }

    private int dp2px(float paramFloat) {
        return (int) (paramFloat * (getResources().getDisplayMetrics()).density + 0.5F);
    }

    private Integer getInteger(@IntegerRes int id) {
        return DLKeyboardUtil.getDefault().getInteger(id);
    }

    /**
     * 切换中英文
     */
    private void switchCNOrEN() {
        this.switchCN_EN ^= true;
        if (this.switchCN_EN) {
            keyboard_shift.setText(R.string.dl_key_lower_case);
        } else {
            keyboard_shift.setText(R.string.dl_key_capital);
        }
        switchKeyboardTextCase();
    }

    /**
     * 切换按键的大小姐
     */
    private void switchKeyboardTextCase() {
        for (Keyboard keyboard : this.mKeyboardList) {
            byte b;
            int keyCode = keyboard.getCode();
            if (this.switchCN_EN) {
                b = -32;
            } else {
                b = 32;
            }
            keyboard.setCode(keyCode + b);
            keyboard.setText(new String(new byte[]{(byte) keyboard.getCode()}));
        }
    }

    /**
     * 是否设置自动黑区域隐藏
     */
    public void setAutoClickBlankHide(boolean autoClickBlankHide) {
        this.autoClickBlankHide = autoClickBlankHide;
        if (autoClickBlankHide) {
            this.mViewHideKeyboard.setOnClickListener(v -> {
                if (mDLKeyboardListener != null) {
                    mDLKeyboardListener.onKeyDown(HIDE_KEYBOARD_CODE);
                }
            });
        } else {
            this.mViewHideKeyboard.setOnClickListener(null);
            this.mViewHideKeyboard.setClickable(false);
        }
    }

    public void setDLKeyboardListener(DLKeyboardViewListener dlKeyboardListener) {
        this.mDLKeyboardListener = dlKeyboardListener;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mDLKeyboardListener = null;
        mKeyboardList.clear();
    }
}
