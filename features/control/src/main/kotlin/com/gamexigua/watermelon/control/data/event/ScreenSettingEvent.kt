package com.gamexigua.watermelon.control.data.event

/**
 * 封装画面设置的消息
 */
data class ScreenSettingEvent(
    val event: Event,
    val eventMessage: Int
) {
    enum class Event {
        // 清晰度
        CLARITY,

        // fps
        FPS,

        // 分辨率
        RESOLUTION,

        // 画面尺寸
        PICTURE_SIZE,
    }
}
