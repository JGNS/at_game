package com.gamexigua.watermelon.core.common.constant

object MMKVTag {

    /**
     * 首页实名认证弹窗, 一天只能显示一次
     */
    const val HOME_AUTH_DIALOG_SHOW = "auth_dialog_show"

    /**
     * 隐私协议弹窗
     */
    const val KEY_PRIVACY_STATUS = "privacy_status"

    /**
     * 游戏详情页游戏是否需要显示提示框
     */
    const val SHOW_BOUNCE_PROMPT_GAME = "SHOW_BOUNCE_PROMPT_GAME"
    /**
     * 透明度
     */
    const val KEY_TRANSPARENCY = "key_transparency"

    /**
     * 鼠标灵敏度
     */
    const val MOUSE_SENSITIVITY = "mouse_sensitivity_new"

    // 需要在用户注销登录的时候清空的tag
    val CLEAR_TAG = arrayOf(
        HOME_AUTH_DIALOG_SHOW,
        SHOW_BOUNCE_PROMPT_GAME,
        KEY_TRANSPARENCY,
        MOUSE_SENSITIVITY,
    )
}