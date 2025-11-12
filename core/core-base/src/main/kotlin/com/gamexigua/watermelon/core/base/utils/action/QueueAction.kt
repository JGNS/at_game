package com.gamexigua.watermelon.core.base.utils.action

interface QueueAction {

    /**
     * 设置下一项行为
     *
     * @param action
     * @return
     */
    fun setNext(action: QueueAction): QueueAction

    /**
     * 通知下一个行为启动
     */
    fun doNext()

    /**
     * 行为实现方法
     */
    fun handle()

    /**
     * 开始启动
     *
     * @return
     */
    fun start(): QueueAction

}