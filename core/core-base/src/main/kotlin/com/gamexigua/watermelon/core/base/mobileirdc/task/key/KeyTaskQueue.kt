package com.gamexigua.watermelon.core.base.mobileirdc.task.key

import java.util.concurrent.BlockingQueue
import java.util.concurrent.LinkedBlockingQueue

/**
 * Created by timmy on 2020/4/10.
 */

class KeyTaskQueue(size: Int) {

    /**
     * 队列 里面都是各个鼠标的事件
     */
    private val mTaskQueue: BlockingQueue<KeyITask>

    // 好多窗口。
    private val mTaskExecutors: Array<KeyTaskExecutor?>

    /**
     * 指定办事的窗口
     *
     * @param size
     */
    init {
        mTaskQueue = LinkedBlockingQueue()
        mTaskExecutors = arrayOfNulls(size)
    }

    /**
     * 开启队列
     */
    fun start() {
        stop()
        // 把各个窗口都打开，让窗口开始上班。
        for (i in mTaskExecutors.indices) {
            mTaskExecutors[i] = KeyTaskExecutor(mTaskQueue)
            mTaskExecutors[i]!!.start()
        }
    }

    /**
     * 关闭队列
     */
    fun stop() {
        for (taskExecutor in mTaskExecutors) {
            taskExecutor?.quit()
        }
    }


    /**
     * 添加一个个事件
     *
     * @param task
     * @param <T>
     * @return
    </T> */
    fun <T : KeyITask> add(task: T): Int {
        if (!mTaskQueue.contains(task)) {
            mTaskQueue.add(task)
        }
        return mTaskQueue.size
    }
}
