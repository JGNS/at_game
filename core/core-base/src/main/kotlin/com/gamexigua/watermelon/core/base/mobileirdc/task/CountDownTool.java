package com.gamexigua.watermelon.core.base.mobileirdc.task;

import android.os.Handler;
import android.os.Message;

import androidx.annotation.NonNull;

import com.gamexigua.watermelon.core.base.mobileirdc.task.key.ICountDown;


/**
 * 倒计时工具类 秒为单位
 */

public abstract class CountDownTool implements ICountDown {

    private long mTotalTime;// 计时总时长
    private boolean isPause;

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            Long second = (Long) msg.obj;
            if (second == 0) {
                finish();
                return;
            }
            if (!isPause) {
                onTick(second);
                second--;
            }

            Message message = obtainMessage();
            message.obj = second;
            sendMessageDelayed(message, 10);
        }
    };

    public CountDownTool(long mTotalTimeSecond) {
        this.mTotalTime = mTotalTimeSecond;
    }

    @Override
    public void start() {
        isPause = false;
        mHandler.removeCallbacksAndMessages(null);
        Message msg = mHandler.obtainMessage();
        msg.obj = mTotalTime;
        mHandler.sendMessage(msg);
    }

    @Override
    public void stop() {
        mHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void pause() {
        isPause = true;
    }

    @Override
    public void resume() {
        isPause = false;
    }

    protected abstract void onTick(long second);

    protected abstract void finish();

}
