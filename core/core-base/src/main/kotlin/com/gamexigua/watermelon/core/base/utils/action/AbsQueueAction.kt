package com.gamexigua.watermelon.core.base.utils.action

abstract class AbsQueueAction : QueueAction {

    private var next: QueueAction? = null

    /**
     * 是否立即执行next
     * 用于区分同步和异步两种行为
     */
    private var doNextNow = true

    /**
     * 避免重复弹窗
     */
    private var dialogShow = false

    override fun setNext(action: QueueAction): QueueAction {
        next = action
        return this
    }

    override fun doNext() {
        next?.start()
    }

    abstract override fun handle()

    override fun start(): QueueAction {
        if (dialogShow) {
            return this
        }

        handle()

        dialogShow = true

        if (doNextNow) {
            doNext()
        }
        return this
    }

    protected fun setIsSyncAction(isSync: Boolean): QueueAction {
        doNextNow = isSync
        return this
    }

    /**
     * dialog 是否已经显示
     */
    fun getDialogStatus(): Boolean {
        return dialogShow
    }
}

