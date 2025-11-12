package com.cloudpc.keyboard.tcrgamepad.button;

import android.content.Context;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.ViewGroup;

import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.view.NormalButtonView;

import org.json.JSONException;
import org.json.JSONObject;


// C0032c
public class NormalButton extends ViewGroup implements IBaseButton {

    private static final String TAG = "NormalButton";
    public NormalButtonModel mButtonModel;
    protected OnInstructionListener mListener;
    private NormalButtonView mButtonView;
    private ButtonStatus mStatus;
    private ClickMode mClickMode;

    public NormalButton(Context context, NormalButtonModel model) {
        super(context);
        this.mStatus = IBaseButton.ButtonStatus.NORMAL;
        this.mButtonModel = model;

        this.mClickMode = ClickMode.values()[Integer.parseInt(model.clickMode)];

        this.mButtonView = new NormalButtonView(context, model.normalViewModel, model.description);
        addView(mButtonView);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        this.mButtonView.layoutView(0, 0, getWidth(), getHeight());
    }

    @Override
    public void layoutView(int left, int top, int suggestedWidth, int suggestedHeight) {
        int newLeft = (int) EditUtil.absoluteFloatValue(this.mButtonModel.left, (float) suggestedWidth);
        int newTop = (int) EditUtil.absoluteFloatValue(this.mButtonModel.top, (float) suggestedHeight);
        int newWidth = (int) EditUtil.absoluteFloatValue(this.mButtonModel.width, (float) suggestedWidth);
        int newHeight = (int) EditUtil.absoluteFloatValue(this.mButtonModel.height, (float) suggestedWidth);
        this.layout(newLeft, newTop, newLeft + newWidth, newTop + newHeight);
    }

    @Override
    public void setOnInstructionListener(OnInstructionListener onInstructionListener) {
        this.mListener = onInstructionListener;
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        ButtonStatus newStatus = this.mStatus;

        switch (actionMasked) {
            case MotionEvent.ACTION_DOWN:
                if (this.mClickMode == ClickMode.NORMAL) {
                    newStatus = ButtonStatus.PRESSED;
                    this.sendClickInstruction(true);
                } else if (this.mClickMode == ClickMode.INSTANT) {
                    newStatus = ButtonStatus.NORMAL;
                    this.sendClickInstruction(true);
                    this.sendClickInstruction(false);
                } else if (this.mClickMode == ClickMode.HOLD) {
                    if (this.mStatus == ButtonStatus.NORMAL) {
                        newStatus = ButtonStatus.PRESSED;
                        this.sendClickInstruction(true);
                    } else if (this.mStatus == ButtonStatus.PRESSED) {
                        newStatus = ButtonStatus.NORMAL;
                        this.sendClickInstruction(false);
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (this.mClickMode == ClickMode.NORMAL) {
                    newStatus = ButtonStatus.NORMAL;
                    this.sendClickInstruction(false);
                }
            case MotionEvent.ACTION_MOVE:
        }

        if (newStatus != this.mStatus) {
            this.mStatus = newStatus;
            this.updateViewForNewStatus();
        }

        super.onTouchEvent(motionEvent);
        return true;
    }

    public void sendClickInstruction(boolean isDown) {
        String clickInstruction = EditFactory.getClickInstruction(this.mButtonModel.key, isDown);
        JSONObject jSONObject = null;

        if (!TextUtils.isEmpty(clickInstruction) && this.mButtonModel.key.startsWith("keyboard")) {
            try {
                JSONObject jSONObject2 = new JSONObject(clickInstruction);
                try {
                    jSONObject2.put("name", this.mButtonModel.key);
                    jSONObject = jSONObject2;
                } catch (JSONException unused) {
                    jSONObject = jSONObject2;
                }

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }

        if (this.mListener != null) {
            if (jSONObject != null) {
                this.mListener.onSend(jSONObject.toString());
            } else {
                this.mListener.onSend(clickInstruction);
            }
        }
    }

    private void updateViewForNewStatus() {
        if (this.mStatus == ButtonStatus.NORMAL && mButtonModel.normalViewModel != null) {
            this.mButtonView.updateWithModel(this.mButtonModel.normalViewModel);
            this.mButtonView.invalidate();
        } else {
            if (this.mStatus == ButtonStatus.PRESSED && mButtonModel.pressedViewModel != null) {
                this.mButtonView.updateWithModel(this.mButtonModel.pressedViewModel);
                this.mButtonView.invalidate();
            }
        }
    }
}
