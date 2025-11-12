package com.gamexigua.watermelon.core.base.mobileirdc.task.mouse;

import java.util.concurrent.BlockingQueue;

/**
 *
 * @author timmy
 * @date 2020/4/8
 */
public class MouseTaskExecutor extends Thread {

    /**
     * 队列, 这里面都是等待发送的鼠标事件
     */
    private BlockingQueue<MouseITask> taskQueue;

    /**
     * 判断当前队列是否正在运行中
     */
    private boolean isRunning = true;

    public MouseTaskExecutor(BlockingQueue<MouseITask> taskQueue) {
        this.taskQueue = taskQueue;
    }


    /**
     * 关闭整个队列
     */
    public void quit() {
        isRunning = false;
        interrupt();
    }

    @Override
    public void run() {
        while (isRunning) {
            MouseITask iTask;
            try {
                /**
                 * 这里要稍微解释下BlockingQueue<T>#take()方法，这个方法当队列里面的item为空的时候，它会一直处于阻塞状态，
                 *
                 * 当队列中进入item的时候它会立刻有一个返回值，它就和ServerSocket.accept()方法一样，所以我们把它放入一个Thread中，以免阻塞调用它的线程（Android中可能是主线程）。
                 */
                iTask = taskQueue.take();
            } catch (InterruptedException e) {
                if (!isRunning) {
                    interrupt();
                    break; // 如果执行到break，后面的代码就无效了。
                }
                // 发生意外了，不是下班状态，那么窗口继续等待。
                continue;
            }

            // 为这个办事的人办事。 发送鼠标事件
            iTask.run();
        }
    }
}
