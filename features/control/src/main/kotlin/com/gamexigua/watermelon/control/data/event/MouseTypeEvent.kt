package com.gamexigua.watermelon.control.data.event

data class MouseTypeEvent(
    val mouseTypeEvent: Event
) {
    enum class Event {
        // 触屏点击
        TOUCH_CLICK,

        // 鼠标点击
        MOUSE_CLICK,

        // 触屏不攻击
        TOUCH_MODE_SCREEN_SLIDE,
    }
}
