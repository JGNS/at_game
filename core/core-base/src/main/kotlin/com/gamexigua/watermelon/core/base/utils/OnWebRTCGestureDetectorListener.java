package com.gamexigua.watermelon.core.base.utils;

import android.view.MotionEvent;

import com.gamexigua.watermelon.core.base.event.MotionEventPoint;

/**
 * @author timmy
 * @date 2020/3/31
 */
public class OnWebRTCGestureDetectorListener {

    /**
     * 单指点击
     *
     * @param e
     */
    public void onSingleTapUp(MotionEvent e) {
    }

    /**
     * 单指连续点击两次
     *
     * @param e
     */
    public void onDoubleTapUp(MotionEvent e) {

    }

    /**
     * 监听到屏幕上有三根手指头点击
     */
    public void onPoint3Click() {

    }

    /**
     * 单根手指滑动(相对坐标)
     *
     * @param dx
     * @param dy
     */
    public void onPoint1Move(int x, int y, int dx, int dy) {

    }

    public void onMouseLeftKeyDown(int x, int y) {

    }

    public void onPoint1LongPressMove(int x, int y, int dx, int dy, boolean isPress) {

    }

    /**
     * 双指唤起键盘右键
     */
    public void onPoint2Click() {

    }

    public void onPoint2Click(MotionEventPoint mMotionEventPoint1, MotionEventPoint mMotionEventPoint2) {

    }

    public void onPoint2Move(int dx, int dy) {

    }
}
