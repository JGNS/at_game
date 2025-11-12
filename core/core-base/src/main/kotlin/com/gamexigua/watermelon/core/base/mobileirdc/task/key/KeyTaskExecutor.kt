package com.gamexigua.watermelon.core.base.mobileirdc.task.key

import java.util.concurrent.BlockingQueue

/**
 * Created by timmy on 2020/4/10.
 */
class KeyTaskExecutor(taskQueue: BlockingQueue<KeyITask>) : Thread() {


    /**
     * 队列, 这里面都是等待发送的鼠标事件
     */
    private var taskQueue: BlockingQueue<KeyITask> = taskQueue

    /**
     * 判断当前队列是否正在运行中
     */
    private var isRunning = true


    /**
     * 关闭整个队列
     */
    fun quit() {
        isRunning = false
        interrupt()
    }

    override fun run() {
        while (isRunning) {
            var iTask: KeyITask?

            try {
                iTask = taskQueue.take()
            } catch (e: InterruptedException) {
                if (!isRunning) {
                    interrupt()
                    break
                }
                continue
            }

            iTask?.run()
        }
    }
}