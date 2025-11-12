package com.gamexigua.watermelon.core.base.event

import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo

enum class QueueDialogEventType {
    QUEUE_DIALOG_SHOW, QUEUE_DIALOG_DISMISS, QUEUE_DIALOG_DATA_UPDATE,
}

data class QueueDialogEvent(
    val eventType: QueueDialogEventType,
    val dispatchQueueInfo: DispatchQueueInfo? = null,
    val gameId: Int? = null,
)