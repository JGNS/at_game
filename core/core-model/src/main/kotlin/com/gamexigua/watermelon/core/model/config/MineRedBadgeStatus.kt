package com.gamexigua.watermelon.core.model.config

data class MineRedBadgeStatus(
    // 任务中心
    var taskCenter: Boolean,
    // 系统消息
    var systemMessage: Boolean,
) {
    fun mainRedBadgeStatus(): Boolean {
        return taskCenter || systemMessage
    }
}