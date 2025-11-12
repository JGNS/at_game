package com.gamexigua.watermelon.core.base.utils;

import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.NonNull;

import com.gamexigua.watermelon.core.base.event.MotionEventPoint;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by timmy on 2020/7/6.
 */
public class WebRTCGestureDetectorUtil implements View.OnTouchListener {

    private long mCurrentDownTime = 0;
    private long mLastDownTime = 0;

    private OnWebRTCGestureDetectorListener mOnWebRTCGestureDetectorListener;
    private Map<Integer, MotionEventPoint> motionEventMap = new HashMap<>();

    private int mTrackId;

    private static final int MIN_TAP_TIME = 200;

    /**
     * 判断两次点击中间的间隔时间
     */
    private static final int DOUBLE_CLICK_INTERVAL_TIME = 250;

    private static final int POINT_1 = 1;
    private static final int POINT_2 = 2;
    private static final int POINT_3 = 3;

    private int downX, downY, lastX, lastY;

    private boolean isLongPress, isMoved;

    /**
     * 按住超过200s然后移动
     */
    private boolean isLongPressMove = false;
    private static final int LONG_PRESS_TIME = 500;

    private int touchSlop;

    private static final int WHAT_LONG_PRESS = 1;

    private Handler mHandler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(@NonNull Message msg) {
            if (msg.what == WHAT_LONG_PRESS) {
                // 说明长按生效了
                isLongPress = true;
                isLongPressMove = true;
                int x = msg.arg1;
                int y = msg.arg2;
                mOnWebRTCGestureDetectorListener.onMouseLeftKeyDown(x, y);
            }
            return false;
        }
    });


    public WebRTCGestureDetectorUtil(View gestureDetectorView, OnWebRTCGestureDetectorListener onWebrtcGestureDetectorListener) {
        gestureDetectorView.setOnTouchListener(this);
        mOnWebRTCGestureDetectorListener = onWebrtcGestureDetectorListener;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (touchSlop == 0) {
            touchSlop = ViewConfiguration.get(v.getContext()).getScaledTouchSlop();
        }

        boolean result = true;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                result = actionDown(event);
                break;
            case MotionEvent.ACTION_MOVE:
                actionMove(event);
                break;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                actionUp(event);
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                mHandler.removeMessages(WHAT_LONG_PRESS);
                mLastDownTime = 0;

                int actionIndex = event.getActionIndex();
                // 记录其余手指的id
                mTrackId = event.getPointerId(actionIndex);

                MotionEventPoint pointerDownMotionEventPoint = new MotionEventPoint();
                pointerDownMotionEventPoint.setActionDownPointX(event.getX(actionIndex));
                pointerDownMotionEventPoint.setActionDownPointY(event.getY(actionIndex));
                motionEventMap.put(mTrackId, pointerDownMotionEventPoint);
                break;
            case MotionEvent.ACTION_POINTER_UP:
                actionIndex = event.getActionIndex();
                int pointerId = event.getPointerId(actionIndex);
                if (pointerId == mTrackId) {
                    //将当前的点分配到这根手指
                    int newIndex;
                    //如果抬起来的这根手指恰好是最后一根则
                    if (actionIndex == event.getPointerCount() - 1) {
                        newIndex = event.getPointerCount() - 2;
                    } else {
                        //如果是其他手指则
                        newIndex = event.getPointerCount() - 1;
                    }
                    mTrackId = event.getPointerId(newIndex);
                }
                break;
            default:
                break;
        }

        return result;
    }

    private void actionUp(MotionEvent event) {
        int pointSize = motionEventMap.size();

        long pointUpTime = System.currentTimeMillis();
        long differenceTime = pointUpTime - mCurrentDownTime;
        if (pointSize == POINT_3 && differenceTime < MIN_TAP_TIME) {
            // 唤起键盘
            if (mOnWebRTCGestureDetectorListener != null) {
                mOnWebRTCGestureDetectorListener.onPoint3Click();
            }
        } else if (pointSize == POINT_2 && differenceTime < MIN_TAP_TIME) {
            if (mOnWebRTCGestureDetectorListener != null) {

                MotionEventPoint mMotionEventPoint1 = null;
                MotionEventPoint mMotionEventPoint2 = null;

                for (Map.Entry<Integer, MotionEventPoint> integerMotionEventPointEntry : motionEventMap.entrySet()) {

                    if (mMotionEventPoint1 == null) {
                        mMotionEventPoint1 = integerMotionEventPointEntry.getValue();
                    } else {
                        mMotionEventPoint2 = integerMotionEventPointEntry.getValue();
                    }
                }

                mOnWebRTCGestureDetectorListener.onPoint2Click(mMotionEventPoint1, mMotionEventPoint2);
            }

        } else if (pointSize == POINT_1 && differenceTime < MIN_TAP_TIME && !isMoved) {
            mOnWebRTCGestureDetectorListener.onSingleTapUp(event);
        } else {
            mLastDownTime = 0;
            if (isLongPressMove && mOnWebRTCGestureDetectorListener != null) {
                int x = (int) event.getX();
                int y = (int) event.getY();

                // 释放鼠标左键
                mOnWebRTCGestureDetectorListener.onPoint1LongPressMove(x, y, 0, 0, false);
            }
        }

        isLongPressMove = false;
        motionEventMap.clear();
        mHandler.removeMessages(WHAT_LONG_PRESS);
        resetTouch(-1, -1);
    }

    private boolean actionDown(MotionEvent event) {
        isLongPress = false;
        isMoved = false;

        mCurrentDownTime = System.currentTimeMillis();

        if (mLastDownTime != 0) {
            if (mCurrentDownTime - mLastDownTime < DOUBLE_CLICK_INTERVAL_TIME) {
                // 是双击
                if (mOnWebRTCGestureDetectorListener != null) {
                    mOnWebRTCGestureDetectorListener.onDoubleTapUp(event);
                }
                return false;
            }
        }
        mLastDownTime = mCurrentDownTime;

        // 记录初始第一次按下的手指id
        mTrackId = event.getPointerId(0);

        resetTouch((int) event.getX(), (int) event.getY());

        MotionEventPoint downEventPoint = new MotionEventPoint();
        downEventPoint.setActionDownPointX(downX);
        downEventPoint.setActionDownPointY(downY);
        motionEventMap.put(mTrackId, downEventPoint);

        // 发送长按事件
        Message message = new Message();
        message.what = WHAT_LONG_PRESS;
        message.arg1 = (int) event.getX();
        message.arg2 = (int) event.getY();
        mHandler.sendMessageDelayed(message, LONG_PRESS_TIME);
        return true;
    }

    private void actionMove(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        if (isMoved) {
            // 开始移动
            pointMove(motionEvent);
        } else if (isLongPressMove) {
            pointMove(motionEvent);
        } else if (Math.abs(downX - x) > touchSlop || Math.abs(downY - y) > touchSlop) {
            // 因为移动过大, 双击取消
            mLastDownTime = 0;
            isMoved = true;
            // 因为移动过大 所以取消单击 长按事件
            mHandler.removeMessages(WHAT_LONG_PRESS);
        } else {
            pointMove(motionEvent);
        }
    }

    private void pointMove(MotionEvent motionEvent) {
        int x = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();
        // 单根手指移动
        int dx = x - lastX;
        int dy = y - lastY;
        if (motionEventMap.size() == POINT_1) {
            if (dx != 0 || dy != 0) {
                if (mOnWebRTCGestureDetectorListener != null) {
                    if (isLongPressMove) {
                        mOnWebRTCGestureDetectorListener.onPoint1LongPressMove(x, y, dx, dy, true);
                    } else {
                        mOnWebRTCGestureDetectorListener.onPoint1Move(x, y, dx, dy);
                    }
                }
            }
        } else if (motionEventMap.size() == POINT_2) {
            if (dx != 0 || dy != 0) {
                if (Math.abs(downX - x) < Math.abs(downY - y)) {
                    mOnWebRTCGestureDetectorListener.onPoint2Move(dx, dy);
                }
            }
        }

        lastX = x;
        lastY = y;
    }

    private void resetTouch(int x, int y) {
        downX = x;
        downY = y;
        lastX = x;
        lastY = y;
    }
}
