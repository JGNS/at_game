package com.antong.keyboard.sa;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.antong.keyboard.R;
import com.antong.keyboard.sa.callback.ControllerEventCallback;
import com.antong.keyboard.sa.callback.IGamepadTouchDelegate;
import com.antong.keyboard.sa.callback.OnEditClickListener;
import com.antong.keyboard.sa.callback.OnKeyEventListener;
import com.antong.keyboard.sa.callback.OnKeyTouchListener;
import com.antong.keyboard.sa.callback.OnPositionChangeListener;
import com.antong.keyboard.sa.callback.OnRockerOperationListener;
import com.antong.keyboard.sa.callback.OnShakeListener;
import com.antong.keyboard.sa.constants.AppVirtualOperateType;
import com.antong.keyboard.sa.constants.ControllerStatus;
import com.antong.keyboard.sa.constants.GameConstants;
import com.antong.keyboard.sa.constants.KeyType;
import com.antong.keyboard.sa.model.ControllerInfo;
import com.antong.keyboard.sa.model.Direction;
import com.antong.keyboard.sa.model.DirectionMode;
import com.antong.keyboard.sa.utils.AppSizeUtils;
import com.antong.keyboard.sa.utils.JsonConvert;
import com.antong.keyboard.sa.utils.SizeUtils;
import com.antong.keyboard.sa.widget.CombineKeyView;
import com.antong.keyboard.sa.widget.KeyView;
import com.antong.keyboard.sa.widget.KeyViewAt;
import com.antong.keyboard.sa.widget.RockerView;
import com.antong.keyboard.sa.widget.RockerViewAt;
import com.antong.keyboard.sa.widget.RouletteKeyView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class GameController extends ConstraintLayout {

    public static final String TAG = "GameController";

    private FrameLayout layoutMask;

    // 初始数据：1，默认数据；2，用户自定义数据
    private List<KeyInfo> keyboardKeys = new ArrayList<>();
    private List<KeyInfo> gamepadKeys = new ArrayList<>();

    // 编辑数据：
    // 1，首次进入时为初始数据，可编辑
    // 2，编辑退出，还原初始数据
    // 3，编辑还原默认，获取默认数据，替换编辑数据为默认数据，等待继续编辑
    // 4，编辑保存，将当前编辑数据保存
    private List<KeyInfo> editKeyboardKeys = new ArrayList<>();
    private List<KeyInfo> editGamepadKeys = new ArrayList<>();

    private List<View> keyboardViews = new ArrayList<>();
    private List<View> gamepadViews = new ArrayList<>();

    private OnEditClickListener listener = null;
    private OnKeyEventListener keyEventListener = null;
    private OnRockerOperationListener rockerListener = null;
    // 新JSON格式的监听器
    private OnKeyEventListener keyEventListener2 = null;
    private OnRockerOperationListener rockerListener2 = null;
    private ControllerEventCallback controllerCallback = null;
    private IGamepadTouchDelegate mGamePadTouchDelegate;

    public GameController(@NonNull Context context) {
        super(context);
        init();
    }

    public GameController(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GameController(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void init() {
        AppSizeUtils.initScreen(getContext());

        LayoutInflater inflater = LayoutInflater.from(getContext());
        View view = inflater.inflate(R.layout.at_view_game_controller, this, true);
        layoutMask = view.findViewById(R.id.layout_mask);
        layoutMask.setClickable(false);
        layoutMask.setFocusable(false);
        layoutMask.setOnTouchListener((v, event) ->
                mGamePadTouchDelegate != null && mGamePadTouchDelegate.onTouch(view, event)
        );
    }

    private KeyInfo currentKey = null;
    private boolean maskEnable = false;
    private AppVirtualOperateType controllerType = AppVirtualOperateType.NONE;

    public KeyInfo getCurrentKey() {
        return currentKey;
    }

    public void setCurrentKey(KeyInfo value) {
        this.currentKey = value;
    }

    public AppVirtualOperateType getControllerType() {
        return controllerType;
    }

    public void setControllerType(AppVirtualOperateType controllerType) {
        if (this.controllerType == controllerType) {
            return;
        }
        this.controllerType = controllerType;
//        switch (controllerType) {
//            case APP_STICK_XBOX:
//                showGamepad();
//                break;
//            case APP_KEYBOARD:
//                showKeyboard();
//                break;
//            default:
//                hideAllKey();
//                break;
//        }
    }

    public boolean isMaskEnable() {
        return maskEnable;
    }

    public void setMaskEnable(boolean maskEnable) {
        this.maskEnable = maskEnable;
        layoutMask.setClickable(maskEnable);
        layoutMask.setFocusable(maskEnable);
        for (int index = 0; index < getChildCount(); index++) {
            View view = getChildAt(index);
            if (view instanceof RouletteKeyView) {
                RouletteKeyView rouletteKeyView = (RouletteKeyView) view;
                rouletteKeyView.setShowRoulette(maskEnable);
                rouletteKeyView.invalidate();
            }
        }
    }

    private void showGamepad() {
        changeViewVisibility(keyboardViews, View.INVISIBLE);
        changeViewVisibility(gamepadViews, View.VISIBLE);
        if (gamepadKeys.isEmpty()) {
            if (controllerCallback != null) {
                controllerCallback.getGamepadData();
            }
        } else {
            if (gamepadViews.isEmpty()) {
                initGamepad(gamepadKeys);
            }
        }
    }

    private void initGamepad(List<KeyInfo> keyInfoList) {
        editGamepadKeys.clear();
        removeAllViews(gamepadViews);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            suppressLayout(true);
        }
        for (KeyInfo item : keyInfoList) {
            KeyInfo keyInfo = item.copy();
            editGamepadKeys.add(keyInfo);
            String type = keyInfo.getType();
            switch (type) {
                case KeyType.GAMEPAD_SQUARE:
                case KeyType.GAMEPAD_ELLIPTIC:
                case KeyType.GAMEPAD_ROUND_MEDIUM:
                case KeyType.GAMEPAD_ROUND_SMALL:
                    addKeyButton(keyInfo);
                    break;
                case KeyType.ROCKER_RIGHT:
                case KeyType.ROCKER_LEFT:
                    addRocker(keyInfo);
                    break;
                case KeyType.ROCKER_CROSS:
                    addCrossRocker(keyInfo);
                    break;

                case KeyType.GAMEPAD_COMBINE:
                    addCombineKey(keyInfo);
                    break;

                case KeyType.GAMEPAD_ROULETTE:
                    addRouletteKey(keyInfo);
                    break;
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            suppressLayout(false);
        }
    }

    /**
     * 编辑模式下，添加十字摇杆控件
     */
    public void addCrossRocker(KeyInfo keyInfo, AppVirtualOperateType type) {
        editGamepadKeys.add(keyInfo);
        addCrossRocker(keyInfo);
        currentKey = keyInfo;
    }

    public RockerView addCrossRocker(KeyInfo keyInfo) {
        RockerView rockerView = new RockerView(getContext());
        rockerView.setBackgroundBitmap(
                ContextCompat.getDrawable(
                        getContext(),
                        R.drawable.img_rocker_cross_default
                )
        );

        rockerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (currentKey != null && listener != null) {
                        listener.onEditKeyClick(currentKey);
                    }
                }
            }
        });

        rockerView.setOnShakeListener(DirectionMode.DIRECTION_8, new OnShakeListener() {
            @Override
            public void onStart() {
            }

            @Override
            public void direction(Direction direction) {
                switch (direction) {
                    case DIRECTION_LEFT:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_left)
                        );
                        break;

                    case DIRECTION_UP:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_up)
                        );
                        break;

                    case DIRECTION_RIGHT:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_right)
                        );
                        break;

                    case DIRECTION_DOWN:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_down)
                        );
                        break;

                    case DIRECTION_UP_LEFT:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_left_up)
                        );
                        break;

                    case DIRECTION_UP_RIGHT:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_right_up)
                        );
                        break;

                    case DIRECTION_DOWN_LEFT:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_left_down)
                        );
                        break;

                    case DIRECTION_DOWN_RIGHT:
                        rockerView.setBackgroundBitmap(
                                ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_cross_right_down)
                        );
                        break;
                }
                if (rockerListener != null) {
                    rockerListener.onRockerDirection(keyInfo, direction);
                }
            }

            @Override
            public void onFinish() {
                rockerView.setBackgroundBitmap(
                        ContextCompat.getDrawable(
                                getContext(),
                                R.drawable.img_rocker_cross_default
                        )
                );
                if (rockerListener != null) {
                    rockerListener.onRockerDirection(keyInfo, Direction.DIRECTION_CENTER);
                }
            }
        });

        rockerView.setPositionChangeListener(new OnPositionChangeListener() {

            @Override
            public void onPositionChange(int left, int top) {
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (currentKey != null) {
                        listener.onEditKeyClick(currentKey);
                    }
                }
            }
        });

        rockerView.setTag(keyInfo.getId());
        rockerView.setAlpha(keyInfo.getOpacity() / 100f);
        ViewGroup.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                SizeUtils.dp2px(keyInfo.getWidth()),
                SizeUtils.dp2px(keyInfo.getHeight())
        );

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            gamepadViews.add(rockerView);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            keyboardViews.add(rockerView);
        }
        rockerView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
        rockerView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
        addView(rockerView, layoutParams);
//        rockerView.post(new Runnable() {
//            @Override
//            public void run() {
//                rockerView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
//                rockerView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
//            }
//        });
        return rockerView;
    }

    private KeyView addKeyButton(KeyInfo keyInfo) {
        KeyView keyView = new KeyView(getContext());
        keyView.setKeyInfo(keyInfo);
        keyView.setClickable(true);
        keyView.setFocusable(true);
        keyView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ControllerStatus controllerStatus = GameConstants.controllerStatus;
                if (controllerStatus == ControllerStatus.Edit) {
                    setCurrentKey(keyInfo);
                    if (currentKey != null && listener != null) {
                        listener.onEditKeyClick(currentKey);
                    }
                }
            }
        });

        keyView.setOnKeyTouchListener(new OnKeyTouchListener() {
            @Override
            public void onKeyTouch(boolean touch) {
                int click = keyInfo.getClick();
                if (click == 0) {
                    keyView.setLongClick(touch);
                    if (keyEventListener != null) {
                        keyEventListener.onButtonPress(keyInfo, touch);
                    }
                } else {
                    boolean longClick = keyView.isLongClick();
                    if (touch) {
                        keyView.setLongClick(!longClick);
                        if (keyEventListener != null) {
                            keyEventListener.onButtonPress(keyInfo, true);
                        }
                    } else {
                        if (!longClick) {
                            if (keyEventListener != null) {
                                keyEventListener.onButtonPress(keyInfo, false);
                            }
                        }
                    }

                }
            }
        });

        keyView.setPositionListener(new OnPositionChangeListener() {
            @Override
            public void onPositionChange(int left, int top) {
                ControllerStatus controllerStatus = GameConstants.controllerStatus;
                if (controllerStatus == ControllerStatus.Edit) {
                    setCurrentKey(keyInfo);
                    if (currentKey != null) {
                        currentKey.changePosition(
                                AppSizeUtils.reconvertLeftSize(left),
                                AppSizeUtils.reconvertTopSize(top));
                        if (listener != null) {
                            listener.onEditKeyClick(currentKey);
                        }
                    }
                }
            }
        });

        keyView.setTag(keyInfo.getId());
        keyView.setAlpha(keyInfo.getOpacity() / 100f);

        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                SizeUtils.dp2px(keyInfo.getWidth()),
                SizeUtils.dp2px(keyInfo.getHeight())
        );

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            gamepadViews.add(keyView);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            keyboardViews.add(keyView);
        }

        addView(keyView, layoutParams);
        keyView.post(() -> {
            keyView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
            keyView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
        });
        return keyView;
    }

    private KeyViewAt addKeyButtonAt(KeyInfo keyInfo) {
        KeyViewAt keyView = new KeyViewAt(getContext());
        keyView.setKeyInfo(keyInfo);
        keyView.setClickable(true);
        keyView.setFocusable(true);
        keyView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ControllerStatus controllerStatus = GameConstants.controllerStatus;
                if (controllerStatus == ControllerStatus.Edit) {
                    setCurrentKey(keyInfo);
                    if (currentKey != null && listener != null) {
                        listener.onEditKeyClick(currentKey);
                    }
                }
            }
        });

        keyView.setOnKeyTouchListener(new OnKeyTouchListener() {
            @Override
            public void onKeyTouch(boolean touch) {
                int click = keyInfo.getClick();
                if (click == 0) {
                    keyView.setLongClick(touch);
                    // 使用新监听器2 for KeyViewAt
                    if (keyEventListener2 != null) {
                        keyEventListener2.onButtonPress(keyInfo, touch);
                    }
                } else {
                    boolean longClick = keyView.isLongClick();
                    if (touch) {
                        keyView.setLongClick(!longClick);
                        if (keyEventListener2 != null) {
                            keyEventListener2.onButtonPress(keyInfo, true);
                        }
                    } else {
                        if (!longClick) {
                            if (keyEventListener2 != null) {
                                keyEventListener2.onButtonPress(keyInfo, false);
                            }
                        }
                    }

                }
            }
        });

        keyView.setPositionListener(new OnPositionChangeListener() {
            @Override
            public void onPositionChange(int left, int top) {
                ControllerStatus controllerStatus = GameConstants.controllerStatus;
                if (controllerStatus == ControllerStatus.Edit) {
                    setCurrentKey(keyInfo);
                    if (currentKey != null) {
                        currentKey.changePosition(
                                AppSizeUtils.reconvertLeftSize(left),
                                AppSizeUtils.reconvertTopSize(top));
                        if (listener != null) {
                            listener.onEditKeyClick(currentKey);
                        }
                    }
                }
            }
        });

        keyView.setTag(keyInfo.getId());
        keyView.setAlpha(keyInfo.getOpacity() / 100f);

        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                SizeUtils.dp2px(keyInfo.getWidth()),
                SizeUtils.dp2px(keyInfo.getHeight())
        );

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            gamepadViews.add(keyView);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            keyboardViews.add(keyView);
        }

        addView(keyView, layoutParams);
        keyView.post(() -> {
            keyView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
            keyView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
        });
        return keyView;
    }

    public void addRocker(KeyInfo keyInfo, AppVirtualOperateType type) {
        if (type == AppVirtualOperateType.APP_STICK_XBOX) {
            editGamepadKeys.add(keyInfo);
        } else if (type == AppVirtualOperateType.APP_KEYBOARD) {
            editKeyboardKeys.add(keyInfo);
        }
        addRocker(keyInfo);
        currentKey = keyInfo;
    }

    /**
     * 创建并添加摇杆控件到面板
     */
    private RouletteKeyView addRouletteKey(KeyInfo keyInfo) {
        RouletteKeyView keyView = new RouletteKeyView(getContext());
        keyView.setKeyInfo(keyInfo);
        keyView.setOnKeyEventListener(keyEventListener);
        keyView.setPositionListener(new OnPositionChangeListener() {
            @Override
            public void onPositionChange(int left, int top) {
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (currentKey != null) {
                        currentKey.changePosition(
                                AppSizeUtils.reconvertLeftSize(left),
                                AppSizeUtils.reconvertTopSize(top)
                        );
                        if (listener != null) {
                            listener.onEditKeyClick(currentKey);
                        }
                    }
                }
            }
        });
        keyView.setTag(keyInfo.getId());
        keyView.setAlpha(keyInfo.getOpacity() / 100f);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                SizeUtils.dp2px(keyInfo.getWidth()),
                SizeUtils.dp2px(keyInfo.getHeight())
        );

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            gamepadViews.add(keyView);
        }
        if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            keyboardViews.add(keyView);
        }

        keyView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
        keyView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
        addView(keyView, layoutParams);

//        keyView.post(new Runnable() {
//            @Override
//            public void run() {
//                keyView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
//                keyView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
//            }
//        });

        return keyView;
    }

    private void showKeyboard() {
        try {
            changeViewVisibility(gamepadViews, View.INVISIBLE);
            changeViewVisibility(keyboardViews, View.VISIBLE);
            if (keyboardKeys.isEmpty()) {
                if (controllerCallback != null) {
                    controllerCallback.getKeyboardData();
                }
            } else {
                if (keyboardViews.isEmpty()) {
                    initKeyboard(keyboardKeys);
                }
            }
        } catch (Exception e) {
//            LogUtils.e(e.getMessage());
        }
    }

    private void initKeyboard(List<KeyInfo> keyInfoList) {
        editKeyboardKeys.clear();
        removeAllViews(keyboardViews);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            suppressLayout(true);
        }
        for (KeyInfo item : keyInfoList) {
            KeyInfo keyInfo = item.copy();
            editKeyboardKeys.add(keyInfo);
            switch (keyInfo.getType()) {
                case KeyType.KEYBOARD_KEY:
                case KeyType.KEYBOARD_MOUSE_UP:
                case KeyType.KEYBOARD_MOUSE_DOWN:
                case KeyType.KEYBOARD_MOUSE_LEFT:
                case KeyType.KEYBOARD_MOUSE_RIGHT:
                case KeyType.KEYBOARD_MOUSE_MIDDLE:
                    addKeyButton(keyInfo);
                    break;
                case KeyType.KEY_BUTTON:
                case KeyType.KEY_MOUSE_CLICK:  // 鼠标点击控件使用相同的处理逻辑
                    addKeyButtonAt(keyInfo);
                    break;
                case KeyType.ROCKER_LETTER:
                case KeyType.ROCKER_ARROW:
                    addRocker(keyInfo);
                    break;
                case KeyType.KEY_JOYSTICK:
                    addRockerAt(keyInfo);
                    break;
                case KeyType.KEY_COMBINE:
                    addCombineKey(keyInfo);
                    break;
                case KeyType.KEY_ROULETTE:
                    addRouletteKey(keyInfo);
                    break;
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            suppressLayout(false);
        }
    }

    private void addCombineKey(KeyInfo keyInfo) {

    }

    /**
     * 创建并添加摇杆控件到操作面板
     */
    private RockerView addRocker(KeyInfo keyInfo) {
        // LogUtils.d("addRocker:" + keyInfo);
        RockerView rockerView = new RockerView(getContext());
        switch (keyInfo.getType()) {
            case KeyType.ROCKER_RIGHT:
                rockerView.setArrowBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                );
                rockerView.setBackgroundBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_bg)
                );
                rockerView.setRockerBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_r)
                );
                rockerView.setOnPositionListener((positionX, positionY) -> {
                    if (rockerListener != null) {
                        rockerListener.onRockerMove(keyInfo, positionX, positionY);
                    }
                });
                break;

            case KeyType.ROCKER_LEFT:
                rockerView.setArrowBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                );
                rockerView.setBackgroundBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_bg)
                );
                rockerView.setRockerBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_l)
                );

                rockerView.setOnPositionListener((positionX, positionY) -> {
                    if (rockerListener != null) {
                        rockerListener.onRockerMove(keyInfo, positionX, positionY);
                    }
                });
                break;

            case KeyType.ROCKER_LETTER:
                rockerView.setArrowBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                );
                rockerView.setBackgroundBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_letter_pad)
                );
                rockerView.setRockerBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_default)
                );
                rockerView.setOnShakeListener(DirectionMode.DIRECTION_8, new OnShakeListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void direction(Direction direction) {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, direction);
                        }
                    }


                    @Override
                    public void onFinish() {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, Direction.DIRECTION_CENTER);
                        }
                    }
                });
                break;

            case KeyType.ROCKER_ARROW:
                rockerView.setArrowBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                );
                rockerView.setBackgroundBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_arrow_pad)
                );
                rockerView.setRockerBitmap(
                        ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_default)
                );
                rockerView.setOnShakeListener(DirectionMode.DIRECTION_8, new OnShakeListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void direction(Direction direction) {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, direction);
                        }
                    }

                    @Override
                    public void onFinish() {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, Direction.DIRECTION_CENTER);
                        }
                    }
                });
                break;
        }

        rockerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // LogUtils.d("onRockerClick:" + keyInfo + ", status:" + controllerStatus);
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (listener != null) {
                        listener.onEditKeyClick(currentKey);
                    }
                }
            }
        });

        rockerView.setPositionChangeListener(new OnPositionChangeListener() {
            @Override
            public void onPositionChange(int left, int top) {
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (currentKey != null) {
                        currentKey.changePosition(
                                AppSizeUtils.reconvertLeftSize(left),
                                AppSizeUtils.reconvertTopSize(top)
                        );
                        if (listener != null) {
                            listener.onEditKeyClick(currentKey);
                        }
                    }
                }
            }
        });

        rockerView.setTag(keyInfo.getId());
        rockerView.setAlpha(keyInfo.getOpacity() / 100f);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                SizeUtils.dp2px(keyInfo.getWidth()),
                SizeUtils.dp2px(keyInfo.getHeight())
        );

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            gamepadViews.add(rockerView);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            keyboardViews.add(rockerView);
        }
        rockerView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
        rockerView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
        addView(rockerView, layoutParams);

//        rockerView.post(new Runnable() {
//            @Override
//            public void run() {
//                rockerView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
//                rockerView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
//            }
//        });

        return rockerView;
    }

    private RockerViewAt addRockerAt(KeyInfo keyInfo) {
        // LogUtils.d("addRocker:" + keyInfo);
        RockerViewAt rockerView = new RockerViewAt(getContext());

        // 先尝试从KeyInfo加载网络图片
        rockerView.setKeyInfo(keyInfo);

        switch (keyInfo.getType()) {
            case KeyType.ROCKER_RIGHT:
                // 如果没有网络图片，使用默认资源
                if (TextUtils.isEmpty(keyInfo.getZoneBackgroundImage())) {
                    rockerView.setArrowBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                    );
                    rockerView.setBackgroundBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_bg)
                    );
                    rockerView.setRockerBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_r)
                    );
                }
                rockerView.setOnPositionListener((positionX, positionY) -> {
                    if (rockerListener != null) {
                        rockerListener.onRockerMove(keyInfo, positionX, positionY);
                    }
                });
                break;

            case KeyType.ROCKER_LEFT:
                // 如果没有网络图片，使用默认资源
                if (TextUtils.isEmpty(keyInfo.getZoneBackgroundImage())) {
                    rockerView.setArrowBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                    );
                    rockerView.setBackgroundBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_bg)
                    );
                    rockerView.setRockerBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_l)
                    );
                }

                rockerView.setOnPositionListener((positionX, positionY) -> {
                    if (rockerListener != null) {
                        rockerListener.onRockerMove(keyInfo, positionX, positionY);
                    }
                });
                break;

            case KeyType.ROCKER_LETTER:
                // 如果没有网络图片，使用默认资源
                if (TextUtils.isEmpty(keyInfo.getZoneBackgroundImage())) {
                    rockerView.setArrowBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                    );
                    rockerView.setBackgroundBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_letter_pad)
                    );
                    rockerView.setRockerBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_default)
                    );
                }
                rockerView.setOnShakeListener(DirectionMode.DIRECTION_8, new OnShakeListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void direction(Direction direction) {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, direction);
                        }
                    }


                    @Override
                    public void onFinish() {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, Direction.DIRECTION_CENTER);
                        }
                    }
                });
                break;

            case KeyType.ROCKER_ARROW:
                // 如果没有网络图片，使用默认资源
                if (TextUtils.isEmpty(keyInfo.getZoneBackgroundImage())) {
                    rockerView.setArrowBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_arrow)
                    );
                    rockerView.setBackgroundBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_arrow_pad)
                    );
                    rockerView.setRockerBitmap(
                            ContextCompat.getDrawable(getContext(), R.drawable.img_rocker_default)
                    );
                }
                rockerView.setOnShakeListener(DirectionMode.DIRECTION_8, new OnShakeListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void direction(Direction direction) {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, direction);
                        }
                    }

                    @Override
                    public void onFinish() {
                        if (rockerListener != null) {
                            rockerListener.onRockerDirection(keyInfo, Direction.DIRECTION_CENTER);
                        }
                    }
                });
                break;
                
            case KeyType.KEY_JOYSTICK:
                // 新JSON格式的摇杆，使用新监听器2
                rockerView.setOnShakeListener(DirectionMode.DIRECTION_8, new OnShakeListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void direction(Direction direction) {
                        if (rockerListener2 != null) {
                            rockerListener2.onRockerDirection(keyInfo, direction);
                        }
                    }

                    @Override
                    public void onFinish() {
                        if (rockerListener2 != null) {
                            rockerListener2.onRockerDirection(keyInfo, Direction.DIRECTION_CENTER);
                        }
                    }
                });
                break;
        }

        rockerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // LogUtils.d("onRockerClick:" + keyInfo + ", status:" + controllerStatus);
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (listener != null) {
                        listener.onEditKeyClick(currentKey);
                    }
                }
            }
        });

        rockerView.setPositionChangeListener(new OnPositionChangeListener() {
            @Override
            public void onPositionChange(int left, int top) {
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    currentKey = keyInfo;
                    if (currentKey != null) {
                        currentKey.changePosition(
                                AppSizeUtils.reconvertLeftSize(left),
                                AppSizeUtils.reconvertTopSize(top)
                        );
                        if (listener != null) {
                            listener.onEditKeyClick(currentKey);
                        }
                    }
                }
            }
        });

        rockerView.setTag(keyInfo.getId());
        rockerView.setAlpha(keyInfo.getOpacity() / 100f);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                SizeUtils.dp2px(keyInfo.getWidth()),
                SizeUtils.dp2px(keyInfo.getHeight())
        );

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            gamepadViews.add(rockerView);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            keyboardViews.add(rockerView);
        }
        rockerView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
        rockerView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
        addView(rockerView, layoutParams);

//        rockerView.post(new Runnable() {
//            @Override
//            public void run() {
//                rockerView.setX(AppSizeUtils.convertLeftSize(keyInfo.getLeft()));
//                rockerView.setY(AppSizeUtils.convertTopSize(keyInfo.getTop()));
//            }
//        });

        return rockerView;
    }

    /**
     * 加载操作面板数据
     */
    public void setControllerData(ControllerInfo data) {
        removeAllView();
        if (data.getType() == GameConstants.keyboardConfig) {
            // 键鼠
            keyboardKeys.clear();
            keyboardKeys.addAll(data.getKeyboard());
            initKeyboard(data.getKeyboard());
        } else if (data.getType() == GameConstants.gamepadConfig) {
            // 手柄
            gamepadKeys.clear();
            gamepadKeys.addAll(data.getKeyboard());
            initGamepad(data.getKeyboard());
        }
    }

    /**
     * 删除按键
     */
    private void deleteKey() {
        if (currentKey != null) {
            View view = findKeyView(this, currentKey);
            if (view != null) {
                if (view.getParent() instanceof ViewGroup) {
                    ((ViewGroup) view.getParent()).removeView(view);
                }
                List<KeyInfo> currentEditKeys = getCurrentEditKeys();
                if (currentEditKeys != null) {
                    currentEditKeys.remove(currentKey);
                }
                currentKey = null;
            }
        }
    }

    /**
     * 查找对应的按键控件
     */
    private View findKeyView(ViewGroup viewGroup, KeyInfo keyInfo) {
        int childCount = viewGroup.getChildCount();
        // LogUtils.d("findKeyView:" + viewGroup + ", childCount:" + childCount);
        for (int index = 0; index < childCount; index++) {
            View childView = viewGroup.getChildAt(index);
            if (childView instanceof KeyView || childView instanceof RockerView ||
                    childView instanceof CombineKeyView || childView instanceof RouletteKeyView) {
                // LogUtils.d("childView:{type:" + childView + ", tag:" + childView.getTag() +
                // ", keyInfo{id:" + keyInfo.getId() + ", type:" + keyInfo.getType() + "}}");
                if (childView.getTag().equals(keyInfo.getId())) {
                    return childView;
                }
            }
        }
        return null;
    }

    /**
     * 获取当前正在编辑的按键信息列表
     */
    public List<KeyInfo> getCurrentEditKeys() {
        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            return new ArrayList<>(editGamepadKeys);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            return new ArrayList<>(editKeyboardKeys);
        }
        return null;
    }

    /**
     * 点击还原默认
     */
    public void restoreDefault() {
        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            if (controllerCallback != null) {
                controllerCallback.getDefaultGamepadData();
            }
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            if (controllerCallback != null) {
                controllerCallback.getDefaultKeyboardData();
            }
        }
    }

    /**
     * 退出编辑，展示编辑前数据
     */
    private void restoreOriginal() {
        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            initGamepad(gamepadKeys);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            initKeyboard(keyboardKeys);
        }
    }

    /**
     * 保存键位配置
     */
    public void saveKeyConfig() {
        JsonObject data = new JsonObject();
        Gson gson = new Gson();

        if (controllerType == AppVirtualOperateType.APP_STICK_XBOX) {
            data.add("keyboard", gson.toJsonTree(editGamepadKeys));
            data.addProperty("type", GameConstants.gamepadConfig);
        } else if (controllerType == AppVirtualOperateType.APP_KEYBOARD) {
            data.add("keyboard", gson.toJsonTree(editKeyboardKeys));
            data.addProperty("type", GameConstants.keyboardConfig);
        }

        if (controllerCallback != null) {
            controllerCallback.updateKeyboardData(data);
        }
    }

    public void controllerChange(int keyType) {
        if (keyType == GameConstants.gamepadConfig) {
            gamepadKeys.clear();
            gamepadKeys.addAll(editGamepadKeys);
            initGamepad(gamepadKeys);
        } else if (keyType == GameConstants.keyboardConfig) {
            keyboardKeys.clear();
            keyboardKeys.addAll(editKeyboardKeys);
            initKeyboard(keyboardKeys);
        }
    }

    private void changeViewVisibility(List<View> views, int visibility) {
        for (View view : views) {
            view.setVisibility(visibility);
        }
    }

    private void hideAllKey() {
        for (int index = 0; index < getChildCount(); index++) {
            View view = getChildAt(index);
            if (view instanceof KeyView || view instanceof RockerView || view instanceof CombineKeyView || view instanceof RouletteKeyView) {
                view.setVisibility(View.INVISIBLE);
            }
        }
    }

    public List<KeyInfo> parseJsonCfg(String str) {
        if (TextUtils.isEmpty(str)) {
            return new ArrayList<>();
        }

        try {
            Gson gson = new Gson();

            // 先判断是新格式还是旧格式
            // 新格式：以 { 开头，包含 controlSets 字段
            // 旧格式：以 [ 开头，直接是数组
            String trimmedStr = str.trim();

            if (trimmedStr.startsWith("[")) {
                // 旧格式：直接是KeyInfo数组
                try {
                    Type listType = new TypeToken<List<KeyInfo>>() {
                    }.getType();
                    List<KeyInfo> keyInfoList = gson.fromJson(str, listType);
                    if (keyInfoList != null) {
                        return keyInfoList;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (trimmedStr.startsWith("{")) {
                // 新格式：包含controlSets的对象
                try {
                    JsonObject root = gson.fromJson(str, JsonObject.class);
                    if (root != null && root.has("controlSets")) {
                        return parseNewJsonFormat(root);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ArrayList<>();
    }

    /**
     * 解析新JSON格式
     */
    private List<KeyInfo> parseNewJsonFormat(JsonObject root) {
        List<KeyInfo> result = new ArrayList<>();
        Gson gson = new Gson();

        try {
            JsonObject controlSets = root.getAsJsonObject("controlSets");
            if (controlSets != null && controlSets.has("default")) {
                com.google.gson.JsonArray controls = controlSets.getAsJsonArray("default");

                int screenWidth = AppSizeUtils.designWidth;
                int screenHeight = AppSizeUtils.designHeight;

                for (int i = 0; i < controls.size(); i++) {
                    JsonObject control = controls.get(i).getAsJsonObject();
                    KeyInfo keyInfo = JsonConvert.parseControlItem(control, screenWidth, screenHeight);
                    if (keyInfo != null) {
                        result.add(keyInfo);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }


    public void setListener(OnEditClickListener listener) {
        this.listener = listener;
    }

    public void setKeyEventListener(OnKeyEventListener keyEventListener) {
        this.keyEventListener = keyEventListener;
    }
    
    public void setKeyEventListener2(OnKeyEventListener keyEventListener2) {
        this.keyEventListener2 = keyEventListener2;
    }

    public void setOnRockerListener(OnRockerOperationListener rockerListener) {
        this.rockerListener = rockerListener;
    }
    
    public void setRockerOperationListener2(OnRockerOperationListener rockerListener2) {
        this.rockerListener2 = rockerListener2;
    }

    public void setControllerCallback(ControllerEventCallback controllerCallback) {
        this.controllerCallback = controllerCallback;
    }

    public void removeAllView(int type) {
        if (type == GameConstants.keyboardConfig) {
            for (View keyboardView : keyboardViews) {
                removeView(keyboardView);
            }
        } else if (type == GameConstants.gamepadConfig) {
            for (View gamepadView : gamepadViews) {
                removeView(gamepadView);
            }
        }
    }

    public void removeAllView() {
        for (View keyboardView : keyboardViews) {
            removeView(keyboardView);
        }
        keyboardViews.clear();

        for (View gamepadView : gamepadViews) {
            removeView(gamepadView);
        }
        gamepadViews.clear();
    }

    private void removeAllViews(List<View> views) {
        for (View view : views) {
            removeView(view);
        }
        views.clear();
    }

    public void setGamePadTouchDelegate(IGamepadTouchDelegate iGamepadTouchDelegate) {
        this.mGamePadTouchDelegate = iGamepadTouchDelegate;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        keyEventListener = null;
        rockerListener = null;
        controllerCallback = null;
        mGamePadTouchDelegate = null;
    }
}
