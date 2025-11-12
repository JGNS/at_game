package com.cloudpc.tcrgui.internal.keyboard;

import android.view.GestureDetector;
import android.view.MotionEvent;

import androidx.annotation.NonNull;

public class KeyboardGestureDetector extends GestureDetector.SimpleOnGestureListener {

    private KeyboardViewInternal mKeyboardViewInternal;

    public KeyboardGestureDetector(KeyboardViewInternal keyboardViewInternal) {
        this.mKeyboardViewInternal = keyboardViewInternal;
    }

    @Override
    public boolean onFling(@NonNull MotionEvent me1, @NonNull MotionEvent me2, float velocityX, float velocityY) {
        if (mKeyboardViewInternal.mPossiblePoly) {
            return false;
        }

        float absX = Math.abs(velocityX);
        float absY = Math.abs(velocityY);
        float deltaX = me2.getX() - me1.getX();
        float deltaY = me2.getY() - me1.getY();
        int travelX = mKeyboardViewInternal.getWidth() / 2;
        int travelY = mKeyboardViewInternal.getHeight() / 2;
        mKeyboardViewInternal.mSwipeTracker.computeCurrentVelocity(1000);
        float endingVelocityX = mKeyboardViewInternal.mSwipeTracker.getXVelocity();
        float endingVelocityY = mKeyboardViewInternal.mSwipeTracker.getYVelocity();
        boolean sendDownKey = false;
        if (velocityX > (float) mKeyboardViewInternal.mSwipeThreshold && absY < absX && deltaX > (float) travelX) {
            if (!(endingVelocityX < velocityX / 4.0F)) {
                mKeyboardViewInternal.swipeRight();
                return true;
            }

            sendDownKey = true;
        } else if (velocityX < (float) (-mKeyboardViewInternal.mSwipeThreshold) && absY < absX && deltaX < (float) (-travelX)) {
            if (!(endingVelocityX > velocityX / 4.0F)) {
                mKeyboardViewInternal.swipeLeft();
                return true;
            }

            sendDownKey = true;
        } else if (velocityY < (float) (-mKeyboardViewInternal.mSwipeThreshold) && absX < absY && deltaY < (float) (-travelY)) {
            if (!(endingVelocityY > velocityY / 4.0F)) {
                mKeyboardViewInternal.swipeUp();
                return true;
            }

            sendDownKey = true;
        } else if (velocityY > (float) mKeyboardViewInternal.mSwipeThreshold && absX < absY / 2.0F && deltaY > (float) travelY) {
            if (!(endingVelocityY < velocityY / 4.0F)) {
                mKeyboardViewInternal.swipeDown();
                return true;
            }

            sendDownKey = true;
        }

        if (sendDownKey) {
            mKeyboardViewInternal.detectAndSendKey(mKeyboardViewInternal.mDownKey, mKeyboardViewInternal.mStartX,
                    mKeyboardViewInternal.mStartY, me1.getEventTime());
        }


        return super.onFling(me1, me2, velocityX, velocityY);
    }
}
