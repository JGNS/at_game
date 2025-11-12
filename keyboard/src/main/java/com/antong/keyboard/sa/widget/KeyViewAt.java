package com.antong.keyboard.sa.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.text.TextUtils;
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
import com.antong.keyboard.sa.utils.ImageLoader;
import com.antong.keyboard.sa.utils.SizeUtils;

public class KeyViewAt extends FrameLayout {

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
    
    private KeyInfo currentKeyInfo;
    private Bitmap normalBitmap;
    private Bitmap pressedBitmap;

    public KeyViewAt(Context context) {
        super(context);
        init();
    }

    public KeyViewAt(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public KeyViewAt(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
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
        this.currentKeyInfo = keyInfo;
        
        // 如果有自定义背景图片URL，加载网络图片
        if (!TextUtils.isEmpty(keyInfo.getBackgroundImage())) {
            loadBackgroundImages(keyInfo);
        } else {
            // 使用默认样式
            String type = keyInfo.getType();
            switch (type) {
                case KeyType.KEYBOARD_KEY:
                case KeyType.GAMEPAD_SQUARE:
                case KeyType.GAMEPAD_ROUND_SMALL:
                case KeyType.GAMEPAD_ROUND_MEDIUM:
                case KeyType.KEY_COMBINE:
                case KeyType.GAMEPAD_COMBINE:
                case KeyType.KEY_BUTTON:
                case KeyType.KEY_MOUSE_CLICK:  // 鼠标点击控件使用相同的渲染逻辑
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
    }
    
    /**
     * 加载网络背景图片
     */
    private void loadBackgroundImages(KeyInfo keyInfo) {
        // 先隐藏所有元素
        tvName.setVisibility(View.GONE);
        tvLabel.setVisibility(View.GONE);
        
        // 加载普通状态图片
        ImageLoader.getInstance().loadImage(keyInfo.getBackgroundImage(), new ImageLoader.ImageLoadCallback() {
            @Override
            public void onLoadSuccess(Bitmap bitmap) {
                normalBitmap = bitmap;
                updateBackground(false);
            }

            @Override
            public void onLoadFailed(String error) {
                // 加载失败，使用默认样式
                showKeyboardKey(keyInfo);
            }
        });
        
        // 加载按下状态图片（如果有）
        if (!TextUtils.isEmpty(keyInfo.getBackgroundImagePressed())) {
            ImageLoader.getInstance().loadImage(keyInfo.getBackgroundImagePressed(), new ImageLoader.ImageLoadCallback() {
                @Override
                public void onLoadSuccess(Bitmap bitmap) {
                    pressedBitmap = bitmap;
                }

                @Override
                public void onLoadFailed(String error) {
                    // 按下状态图片加载失败，使用普通状态
                    pressedBitmap = normalBitmap;
                }
            });
        } else {
            pressedBitmap = normalBitmap;
        }
        
        // 如果有标签文字，显示在按钮中心
        if (!TextUtils.isEmpty(keyInfo.getText())) {
            tvName.setText(keyInfo.getText());
            tvName.setVisibility(View.VISIBLE);
            tvName.setBackground(null);  // 移除文字背景，让文字透明显示在图片上
            // 设置文字居中（补充确保）
            tvName.setGravity(android.view.Gravity.CENTER);
            // 设置文字布局参数为match_parent，确保填充整个按钮区域
            FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            );
            textParams.gravity = android.view.Gravity.CENTER;
            tvName.setLayoutParams(textParams);
        }
    }
    
    /**
     * 更新背景图片（根据按下状态）
     */
    private void updateBackground(boolean pressed) {
        Bitmap targetBitmap = pressed ? pressedBitmap : normalBitmap;
        if (targetBitmap != null && !targetBitmap.isRecycled()) {
            setBackground(new BitmapDrawable(getResources(), targetBitmap));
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
        // 设置 tvName 为 MATCH_PARENT 以填充整个按钮区域
        LayoutParams layoutParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        layoutParams.gravity = android.view.Gravity.CENTER;
        tvName.setText(keyInfo.getText());
        tvName.setLayoutParams(layoutParams);
        tvName.setGravity(android.view.Gravity.CENTER);
        
        String type = keyInfo.getType();
        switch (type) {
            case KeyType.KEYBOARD_KEY:
            case KeyType.KEY_BUTTON:
                String labelText = KeyConstants.keyControl.get(keyInfo.getInputOp());
                if (labelText == null) {
                    labelText = KeyConstants.keyNumber.get(keyInfo.getInputOp());
                }
                tvLabel.setText(labelText);
                tvLabel.setVisibility(View.VISIBLE);
                tvName.setVisibility(View.VISIBLE);
                break;
            case KeyType.GAMEPAD_SQUARE:
                tvName.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.selector_key_middle_bg));
                break;
        }
        tvName.setVisibility(View.VISIBLE);
    }

    private void showKeyboardMouse(KeyInfo keyInfo) {
        // 设置 ivIcon 为 MATCH_PARENT 以填充整个按钮区域并居中
        LayoutParams layoutParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        layoutParams.gravity = android.view.Gravity.CENTER;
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
                // 如果使用了自定义背景图片，切换到按下状态
                if (normalBitmap != null) {
                    updateBackground(true);
                }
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
                // 如果使用了自定义背景图片，切换回普通状态
                if (normalBitmap != null) {
                    updateBackground(false);
                }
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
