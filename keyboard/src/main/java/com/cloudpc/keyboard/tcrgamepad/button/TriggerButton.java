package com.cloudpc.keyboard.tcrgamepad.button;

import android.content.Context;

import com.cloudpc.keyboard.model.TriggerButtonModel;
import com.google.gson.JsonObject;

import java.util.Timer;
import java.util.TimerTask;

public class TriggerButton extends NormalButton {

    private static final String TAG = "TriggerButton";
    private final float mDamperStep;
    private final int mMaxValue;
    private int mDamperValue;
    private Timer mTimer;
    private long mLastTriggerTime;

    public TriggerButton(Context context, TriggerButtonModel model) {
        super(context, model);
        this.mLastTriggerTime = 0L;
        this.mMaxValue = Integer.parseInt(((TriggerButtonModel) this.mButtonModel).maxValue);
        this.mDamperStep = Float.parseFloat(((TriggerButtonModel) this.mButtonModel).damperStep);
    }

    @Override
    public void sendClickInstruction(boolean isDown) {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer = null;
        }

        this.mTimer = new Timer();
        this.mLastTriggerTime = System.currentTimeMillis();
        this.mTimer.schedule(new TimerTask() {
            public void run() {
                post(() -> {
                    long currentTimeMillis = System.currentTimeMillis();
                    mDamperValue = (int) ((float) mDamperValue + (float) (currentTimeMillis - mLastTriggerTime) * mDamperStep * (float) (isDown ? 1 : -1));
                    mLastTriggerTime = currentTimeMillis;
                    mDamperValue = Math.max(Math.min(mDamperValue, mMaxValue), 0);
                    boolean isRealUp = !isDown & mDamperValue == 0;
                    sendTriggerInstruction(!isRealUp);
                    if ((isDown && mDamperValue == mMaxValue || isRealUp) && mTimer != null) {
                        mTimer.cancel();
                        mTimer = null;
                    }

                });
            }
        }, 0L, 50L);
    }

    private void sendTriggerInstruction(boolean isDown) {
        if (this.mListener != null) {
            JsonObject jsonObject = new JsonObject();
            if (this.mButtonModel.key.equals("trigger_lt_max")) {
                jsonObject.addProperty("type", "lt");
            }
            if (this.mButtonModel.key.equals("trigger_rt_max")) {
                jsonObject.addProperty("type", "rt");
            }

            jsonObject.addProperty("x", this.mDamperValue);
            jsonObject.addProperty("down", isDown);
            this.mListener.onSend(jsonObject.toString());
        }
    }
}
