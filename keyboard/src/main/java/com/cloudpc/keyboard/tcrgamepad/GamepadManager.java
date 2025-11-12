package com.cloudpc.keyboard.tcrgamepad;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.core.content.ContextCompat;

import com.cloudpc.editor.GamepadEditor;
import com.cloudpc.editor.VirtualGamepad;
import com.cloudpc.keyboard.api.Gamepad;
import com.cloudpc.keyboard.api.Keyboard;
import com.cloudpc.keyboard.api.Mouse;
import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;
import com.cloudpc.keyboard.utils.ButtonInfo;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;
import com.gamexigua.watermelon.keyboard.R;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

public class GamepadManager extends RelativeLayout implements IBaseButton.OnInstructionListener {

    private static final String kVersion = "2.0";
    private static final String TAG = "GamepadManager";
    private boolean isInited;
    private VirtualGamepad mGamepad;
    private GamepadEditor mEditor;
    private OnEditListener mEditListener;
    private IGamepadTouchDelegate mGamePadTouchDelegate;

    private Keyboard onKeyboardListener;
    private Mouse onMouseListener;
    private Gamepad onGamePadListener;

    public GamepadManager(Context context) {
        this(context, null, 0);
    }

    public GamepadManager(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GamepadManager(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.isInited = false;
        setBackgroundColor(Color.TRANSPARENT);
    }

    public void innerShowGamepad(List<BaseButtonModel> list) {
        if (this.mGamepad != null) {
            removeView(this.mGamepad);
            this.mGamepad = null;
        }

        this.mGamepad = new VirtualGamepad(this.getContext(), null, 0);
        this.mGamepad.setOnInstructionListener(this);
        this.mGamepad.setGamePadTouchDelegate(this.mGamePadTouchDelegate);

        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        this.mGamepad.setLayoutParams(lp);
        this.mGamepad.modelList = list;

        for (BaseButtonModel buttonModel : list) {
            if (buttonModel != null && buttonModel.key != null) {
                ButtonInfo buttonInfo = EditFactory.getButtonInfo(buttonModel.key);
                if (buttonInfo != null) {
                    this.mGamepad.hasGamepadButton = buttonInfo.isXboxButton;
                }
            }
        }

        this.addView(this.mGamepad, 0);

        if (this.mEditor != null) {
            this.mEditor.setVisibility(View.INVISIBLE);
        }
    }

    private void innerShowEditor(List<BaseButtonModel> list) {
        if (this.mEditor != null) {
            removeView(this.mEditor);
            this.mEditor = null;
        }

        this.mEditor = new GamepadEditor(getContext(), null, 0);
        this.mEditor.setOnEditListener((isChanged, list1) -> {
            mEditor.setVisibility(View.INVISIBLE);
            if (mEditListener != null) {
                String json = "";
                if (isChanged) {
                    json = new Gson().toJson(list1);
                }
                mEditListener.onFinishEdit(isChanged, json);
            }
        });
        this.mEditor.mModelList = list;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        int color = ContextCompat.getColor(getContext(), R.color.color_30_black);
        this.mEditor.setBackgroundColor(color);
        addView(this.mEditor, layoutParams);
        if (this.mGamepad != null) {
            this.mGamepad.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * 设置键盘的透明度
     *
     * @param transparency 透明度百分比
     */
    public void setKeyTransparency(int transparency) {
        if (this.mGamepad == null) {
            return;
        }

        // 调整键盘的透明度
        int childCount = this.mGamepad.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = this.mGamepad.getChildAt(i);
            childAt.setAlpha(transparency * 0.01f);
        }
    }

    public interface OnEditListener {
        void onFinishEdit(boolean isChanged, String str);
    }

    private void handleMouseEvent(String str, JSONObject jSONObject) {
        if (str.equals("mousescroll")) {
            int delta = (int) this.getJsonValue(jSONObject, "delta");
            onMouseScroll(delta);
        } else {
            String upperCase = str.substring(5).toUpperCase(Locale.ENGLISH);
            Mouse.KeyType mouseKeyType = Mouse.KeyType.valueOf(upperCase);
            boolean isDown = (boolean) getJsonValue(jSONObject, "down");

            onMouseKey(mouseKeyType, isDown);
        }
    }

    private void handleTriggerEvent(String str, JSONObject jSONObject) {
        String upperCase = str.toUpperCase(Locale.ENGLISH);
        int valueX = (int) getJsonValue(jSONObject, "x");
        boolean isDown = (boolean) getJsonValue(jSONObject, "down");
        Gamepad.KeyType keyType = Gamepad.KeyType.valueOf(upperCase);
        onGamepadTrigger(keyType, valueX, isDown);
    }

    private void handleAxisEvent(String str, JSONObject jSONObject) {
        Gamepad.KeyType keyType;
        if (str.equals("axisleft")) {
            keyType = Gamepad.KeyType.LS;
        } else {
            keyType = Gamepad.KeyType.RS;
        }

        int valueX = (int) this.getJsonValue(jSONObject, "x");
        int valueY = (int) this.getJsonValue(jSONObject, "y");

        onGamepadStick(keyType, valueX, valueY);

    }

    private void handleGamePadKeyEvent(JSONObject jSONObject) {
        int key = (int) getJsonValue(jSONObject, "key");
        boolean isDown = (boolean) getJsonValue(jSONObject, "down");
        onGamepadKey(key, isDown);
    }

    private void handleKeyboardEvent(JSONObject jSONObject) {
        int key = (int) getJsonValue(jSONObject, "key");
        boolean isDown = (boolean) getJsonValue(jSONObject, "down");
        String str = (String) getJsonValue(jSONObject, "name");
        if (key == 16 || key == 17 || key == 18) {
            if (!TextUtils.isEmpty(str)) {
                onKeyboard(key, isDown, str.charAt(str.length() - 1) != 'R');
            } else {
                onKeyboard(key, isDown);
            }
        } else {
            onKeyboard(key, isDown);
        }
    }

    private Object getJsonValue(JSONObject jSONObject, String str) {
        Object obj = null;

        if (jSONObject.has(str) && !jSONObject.isNull(str)) {
            try {
                obj = jSONObject.get(str);
            } catch (JSONException e) {
                return obj;
            }
            return obj;
        }

        return obj;
    }

    @Override
    public void onSend(String str) {
        JSONObject jSONObject = null;
        String str2 = "";
        if (!TextUtils.isEmpty(str)) {
            try {
                jSONObject = new JSONObject(str);
                str2 = jSONObject.getString("type");
            } catch (JSONException exception) {
                exception.printStackTrace();
            }

            if (str2.startsWith("mouse")) {
                handleMouseEvent(str2, jSONObject);
            } else if (str2.startsWith("keyboard")) {
                handleKeyboardEvent(jSONObject);
            } else if (str2.startsWith("gamepad")) {
                handleGamePadKeyEvent(jSONObject);
            } else if (str2.startsWith("axis")) {
                handleAxisEvent(str2, jSONObject);
            } else if (str2.equals("lt") || str2.equals("rt")) {
                handleTriggerEvent(str2, jSONObject);
            } else if (str2.startsWith("key_seq")) {
                handleKeySeqEvent(jSONObject);
            } else {
                Log.e(TAG, "unknown event type:" + str2);
            }
        }
    }

    public void setEditListener(OnEditListener onEditListener) {
        this.mEditListener = onEditListener;
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (this.isInited) {
            return;
        }

        this.isInited = true;
        if (EditUtil.editorParentViewWidth != getWidth()) {
            EditUtil.editorParentViewWidth = getWidth();
            EditUtil.pixelPerUIPoint = getWidth() / 1920.0f;
        }
    }

    public void showGamepad(String str) {
        innerShowGamepad(EditFactory.parseJsonCfg(str));
    }

    public boolean needConnected() {
        if (mGamepad == null) {
            return false;
        }
        return mGamepad.hasGamepadButton;
    }

    public void editGamepad(String str) {
        innerShowEditor(EditFactory.parseJsonCfg(str));
    }

    public void setGamePadTouchDelegate(IGamepadTouchDelegate iGamepadTouchDelegate) {
        if (mGamepad != null) {
            mGamepad.setGamePadTouchDelegate(iGamepadTouchDelegate);
        } else {
            this.mGamePadTouchDelegate = iGamepadTouchDelegate;
        }
    }

    private void onKeyboard(int key, boolean isDown, boolean isLeft) {
        if (onKeyboardListener != null) {
            onKeyboardListener.onKeyboard(key, isDown, isLeft);
        }
    }

    private void onKeyboard(int key, boolean isDown) {
        if (onKeyboardListener != null) {
            onKeyboardListener.onKeyboard(key, isDown);
        }
    }

    private void onMouseScroll(float delta) {
        if (onMouseListener != null) {
            onMouseListener.onMouseScroll(delta);
        }
    }

    private void onMouseKey(Mouse.KeyType mouseKeyType, boolean isDown) {
        if (onMouseListener != null) {
            onMouseListener.onMouseKey(mouseKeyType, isDown);
        }
    }

    private void onGamepadTrigger(Gamepad.KeyType keyType, int valueX, boolean isDown) {
        if (onGamePadListener != null) {
            onGamePadListener.onGamepadTrigger(keyType, valueX, isDown);
        }
    }

    private void onGamepadStick(Gamepad.KeyType keyType, int valueX, int valueY) {
        if (onGamePadListener != null) {
            onGamePadListener.onGamepadStick(keyType, valueX, valueY);
        }
    }

    private void onGamepadKey(int key, boolean isDown) {
        if (onGamePadListener != null) {
            onGamePadListener.onGamepadKey(key, isDown);
        }
    }

    public void setOnKeyboardListener(Keyboard onKeyboardListener) {
        this.onKeyboardListener = onKeyboardListener;
    }

    public void setOnMouseListener(Mouse onMouseListener) {
        this.onMouseListener = onMouseListener;
    }

    public void setOnGamePadListener(Gamepad onGamePadListener) {
        this.onGamePadListener = onGamePadListener;
    }

    private void handleKeySeqEvent(JSONObject jSONObject) {
        try {
            JSONArray keys = jSONObject.getJSONArray("keys");
            int length = keys.length();
            for (int i = 0; i < length; i++) {
                onSend(keys.getString(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}

