package com.cloudpc.keyboard.tcrgamepad.button;

import android.content.Context;
import android.view.MotionEvent;

import com.cloudpc.keyboard.view.StickButtonView;
import com.cloudpc.keyboard.model.StickButtonModel;
import com.cloudpc.keyboard.utils.EditUtil;
import com.google.gson.JsonObject;

public class StickButton extends CompoundButton {

    private static final String TAG = "TCRStickButton";

    private final StickButtonModel mModel;

    private int mLastX;
    private int mLastY;

    public StickButton(Context context, StickButtonModel model) {
        super(context);
        this.mModel = model;
        if (mModel == null) {
            return;
        }
        setClipChildren(false);
        this.mButtonView = new StickButtonView(context, mModel);
        addView(mButtonView);
    }

    @Override
    public void onLayout(boolean changed, int l, int t, int r, int b) {
        this.mButtonView.layoutView(0, 0, getWidth(), getHeight());
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                this.mButtonView.setInnerCenter((int) event.getX(), (int) event.getY());
                this.mButtonView.setPressedStatus(true);
                this.touchMove(event);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                this.mButtonView.setPressedStatus(false);
                this.damperToZero();
                break;
            case MotionEvent.ACTION_MOVE:
                this.touchMove(event);
                break;
            default:
                // TLog.d("StickButton", "do not handle event:" + event.toString());
        }

        return true;
    }

    private void damperToZero() {
        int x = Math.abs(this.mLastX);
        int y = Math.abs(this.mLastY);

        int stepX = (int) Math.floor((double) x / 3.0D);
        int stepY = (int) Math.floor((double) y / 3.0D);

        int signX = this.mLastX >= 0 ? 1 : -1;
        int signY = this.mLastY >= 0 ? 1 : -1;

        if (stepX <= 1000) {
            stepX = x;
        }

        if (stepY <= 1000) {
            stepY = y;
        }

        while (true) {
            x = Math.max(x - stepX, 0);
            y = Math.max(y - stepY, 0);

            JsonObject jsonObject = new JsonObject();
            if (this.mModel.key.equals("stick_left")) {
                jsonObject.addProperty("type", "axisleft");
            }

            if (this.mModel.key.equals("stick_right")) {
                jsonObject.addProperty("type", "axisright");
            }

            jsonObject.addProperty("x", x * signX);
            jsonObject.addProperty("y", y * signY);

            if (this.mListener != null) {
                this.mListener.onSend(jsonObject.toString());
            }

            if (x == 0 && y == 0) {
                return;
            }
        }
    }

    @Override
    public void layoutView(int left, int top, int suggestedWidth, int suggestedHeight) {
        int newLeft = (int) EditUtil.absoluteFloatValue(this.mModel.left, (float) suggestedWidth);
        int newTop = (int) EditUtil.absoluteFloatValue(this.mModel.top, (float) suggestedHeight);
        int newWidth = (int) EditUtil.absoluteFloatValue(this.mModel.width, (float) suggestedWidth);
        int newHeight = (int) EditUtil.absoluteFloatValue(this.mModel.height, (float) suggestedWidth);
        this.layout(newLeft, newTop, newLeft + newWidth, newTop + newHeight);
    }

    @Override
    protected void onTouchMove(float newX, float newY, float centerX, float centerY, float sideX, float sideY, float angle, float radius) {
        double sinAngle = Math.sin((double) angle);
        double cosAngle = Math.cos((double) angle);
        if (radius > (float) this.mButtonView.mOuterRadius) {
            newX = (float) ((double) centerX + sinAngle * (double) this.mButtonView.mOuterRadius);
            newY = (float) ((double) centerY - cosAngle * (double) this.mButtonView.mOuterRadius);
            radius = (float) this.mButtonView.mOuterRadius;
        }

        this.mButtonView.setInnerCenter((int) newX, (int) newY);
        radius = radius * 0x7FFE / (float) this.mButtonView.mOuterRadius;
        sendInstruction((int) (sinAngle * (double) radius), (int) (cosAngle * (double) radius));
    }

    private void sendInstruction(int x, int y) {
        if (this.mListener != null) {
            JsonObject jsonObject = new JsonObject();
            if (this.mModel.key.equals("stick_left")) {
                jsonObject.addProperty("type", "axisleft");
            }
            if (this.mModel.key.equals("stick_right")) {
                jsonObject.addProperty("type", "axisright");
            }
            jsonObject.addProperty("x", x);
            jsonObject.addProperty("y", y);
            this.mListener.onSend(jsonObject.toString());
        }
    }

}
