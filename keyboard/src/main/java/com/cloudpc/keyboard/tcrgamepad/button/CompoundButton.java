package com.cloudpc.keyboard.tcrgamepad.button;

import android.content.Context;
import android.view.MotionEvent;
import android.view.ViewGroup;

import com.cloudpc.keyboard.view.CompoundButtonView;

// AbstractC0027a
public abstract class CompoundButton extends ViewGroup implements IBaseButton {

    public CompoundButtonView mButtonView;
    public OnInstructionListener mListener;

    public CompoundButton(Context context) {
        super(context);
    }

    @Override
    public void setOnInstructionListener(OnInstructionListener listener) {
        this.mListener = listener;
    }

    @Override
    public abstract void onLayout(boolean changed, int l, int t, int r, int b);

    @Override
    public abstract void layoutView(int var1, int var2, int var3, int var4);

    protected void touchMove(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();
        float centerX = (float) this.mButtonView.mCenterX;
        float centerY = (float) this.mButtonView.mCenterY;
        float sideX = touchX - centerX;
        float sideY = touchY - centerY;
        float angle;

        float pi = (float) Math.PI;

        if ((double) Math.abs(sideX) <= 1.0E-5D) {
            angle = touchY < centerY ? 0.0F : pi;
        } else {
            angle = (float) Math.atan(sideY / sideX) + (touchX >= centerX ? (pi / 2) : (pi * 1.5f));
        }

        float radius = (float) Math.sqrt(Math.pow(sideX, 2.0D) + Math.pow((double) sideY, 2.0D));
        this.onTouchMove(touchX, touchY, centerX, centerY, sideX, sideY, angle, radius);
    }

    protected abstract void onTouchMove(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8);

}
