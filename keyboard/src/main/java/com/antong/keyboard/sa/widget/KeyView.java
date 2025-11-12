package com.antong.keyboard.sa.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.antong.keyboard.R;
import com.antong.keyboard.sa.KeyInfo;
import com.antong.keyboard.sa.callback.OnKeyTouchListener;
import com.antong.keyboard.sa.callback.OnPositionChangeListener;
import com.antong.keyboard.sa.constants.ControllerStatus;
import com.antong.keyboard.sa.constants.GameConstants;
import com.antong.keyboard.sa.constants.KeyConstants;
import com.antong.keyboard.sa.constants.KeyType;
import com.antong.keyboard.sa.utils.SizeUtils;

public class KeyView extends FrameLayout {

    private boolean isDrag = false;
    private float lastX = 0;
    private float lastY = 0;
    private int parentWidth = 0;
    private int parentHeight = 0;

    private boolean longClick = false;

    private OnPositionChangeListener positionListener = null;
    private OnKeyTouchListener onKeyTouchListener = null;

    private int firstTouchId = 0;

    private AppCompatTextView tvName;
    private AppCompatTextView tvLabel;
    private ImageView ivIcon;

    public KeyView(Context context) {
        super(context);
        init();
    }

    public KeyView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public KeyView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View view = inflater.inflate(R.layout.at_view_key, this, true);
        tvName = view.findViewById(R.id.tv_name);
        tvLabel = view.findViewById(R.id.tv_label);
        ivIcon = view.findViewById(R.id.iv_icon);
    }

    public void setKeyInfo(KeyInfo keyInfo) {
        String type = keyInfo.getType();
        switch (type) {
            case KeyType.KEYBOARD_KEY:
            case KeyType.GAMEPAD_SQUARE:
            case KeyType.GAMEPAD_ROUND_SMALL:
            case KeyType.GAMEPAD_ROUND_MEDIUM:
            case KeyType.KEY_COMBINE:
            case KeyType.GAMEPAD_COMBINE:
                showKeyboardKey(keyInfo);
                break;

            case KeyType.KEYBOARD_MOUSE_LEFT:
            case KeyType.KEYBOARD_MOUSE_RIGHT:
            case KeyType.KEYBOARD_MOUSE_MIDDLE:
            case KeyType.KEYBOARD_MOUSE_UP:
            case KeyType.KEYBOARD_MOUSE_DOWN:
            case KeyType.GAMEPAD_ELLIPTIC:
                showKeyboardMouse(keyInfo);
                break;
        }
    }

    public void setPositionListener(OnPositionChangeListener positionListener) {
        this.positionListener = positionListener;
    }

    public void setOnKeyTouchListener(OnKeyTouchListener onKeyTouchListener) {
        this.onKeyTouchListener = onKeyTouchListener;
    }

    public boolean isLongClick() {
        return longClick;
    }

    public void setLongClick(boolean longClick) {
        this.longClick = longClick;
        setSelected(longClick);
    }


    private void showKeyboardKey(KeyInfo keyInfo) {
        LayoutParams layoutParams = new LayoutParams(SizeUtils.dp2px(keyInfo.getWidth()), SizeUtils.dp2px(keyInfo.getHeight()));
        tvName.setText(keyInfo.getText());
        tvName.setLayoutParams(layoutParams);
        String type = keyInfo.getType();
        switch (type) {
            case KeyType.KEYBOARD_KEY:
                String labelText = KeyConstants.keyControl.get(keyInfo.getInputOp());
                if (labelText == null) {
                    labelText = KeyConstants.keyNumber.get(keyInfo.getInputOp());
                }
                tvLabel.setText(labelText);
                tvLabel.setVisibility(View.VISIBLE);
                break;
            case KeyType.GAMEPAD_SQUARE:
                tvName.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.selector_key_middle_bg));
                break;
        }
        tvName.setVisibility(View.VISIBLE);
    }

    private void showKeyboardMouse(KeyInfo keyInfo) {
        LayoutParams layoutParams = new LayoutParams(SizeUtils.dp2px(keyInfo.getWidth()), SizeUtils.dp2px(keyInfo.getHeight()));
        ivIcon.setVisibility(View.VISIBLE);
        String type = keyInfo.getType();
        switch (type) {
            case KeyType.KEYBOARD_MOUSE_LEFT:
                ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_mouse_left));
                break;
            case KeyType.KEYBOARD_MOUSE_RIGHT:
                ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_mouse_right));
                break;
            case KeyType.KEYBOARD_MOUSE_MIDDLE:
                ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_mouse_middle));
                break;
            case KeyType.KEYBOARD_MOUSE_UP:
                ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_pulley_up));
                break;
            case KeyType.KEYBOARD_MOUSE_DOWN:
                ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_pulley_down));
                break;
            case KeyType.GAMEPAD_ELLIPTIC:
                if (keyInfo.getInputOp() == GameConstants.gamepadSettingValue) {
                    ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_key_setting));
                }
                if (keyInfo.getInputOp() == GameConstants.gamepadMenuValue) {
                    ivIcon.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.selector_key_menu));
                }
                break;
        }
        ivIcon.setLayoutParams(layoutParams);
    }

    public void updateText(String text) {
        if (tvName.getVisibility() == View.VISIBLE) {
            tvName.setText(text);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int actionMasked = event.getActionMasked();
        switch (actionMasked) {
            case MotionEvent.ACTION_DOWN:
                setPressed(true);
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    isDrag = false;
                    ViewParent viewParent = getParent();
                    if (viewParent instanceof ViewGroup) {
                        parentWidth = ((ViewGroup) viewParent).getWidth();
                        parentHeight = ((ViewGroup) viewParent).getHeight();
                    }
                    lastX = event.getX();
                    lastY = event.getY();
                } else if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                    firstTouchId = event.getPointerId(event.getActionIndex());
                    if (onKeyTouchListener != null) {
                        onKeyTouchListener.onKeyTouch(true);
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                break;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                setPressed(false);
                if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                    if (event.getPointerId(event.getActionIndex()) == firstTouchId) {
                        if (onKeyTouchListener != null) {
                            onKeyTouchListener.onKeyTouch(false);
                        }
                    }
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex()) == firstTouchId) {
                    if (onKeyTouchListener != null) {
                        onKeyTouchListener.onKeyTouch(false);
                    }
                }
        }
        return event.getPointerId(event.getActionIndex()) == firstTouchId;
    }
}
