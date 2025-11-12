package com.gamexigua.watermelon.core.base.mobileirdc.task.mouse;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Created by timmy on 2020/4/8.
 */
public class MouseTaskQueue {

    /**
     * 队列 里面都是各个鼠标的事件
     */
    private BlockingQueue<MouseITask> mTaskQueue;
    // 好多窗口。
    private MouseTaskExecutor[]       mTaskExecutors;

    /**
     * 指定办事的窗口
     *
     * @param size
     */
    public MouseTaskQueue(int size) {
        mTaskQueue = new LinkedBlockingQueue<>();
        mTaskExecutors = new MouseTaskExecutor[size];
    }

    /**
     * 开启队列
     */
    public void start() {
        stop();
        // 把各个窗口都打开，让窗口开始上班。
        for (int i = 0; i < mTaskExecutors.length; i++) {
            mTaskExecutors[i] = new MouseTaskExecutor(mTaskQueue);
            mTaskExecutors[i].start();
        }
    }

    /**
     * 关闭队列
     */
    public void stop() {
        if (mTaskExecutors != null) {
            for (MouseTaskExecutor taskExecutor : mTaskExecutors) {
                if (taskExecutor != null) {
                    taskExecutor.quit();
                }
            }
        }
    }

    /**
     * 添加一个个事件
     *
     * @param task
     * @param <T>
     * @return
     */
    public <T extends MouseITask> int add(T task) {
        if (!mTaskQueue.contains(task)) {
            mTaskQueue.add(task);
        }

        return mTaskQueue.size();
    }
}
