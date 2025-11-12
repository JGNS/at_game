package com.gamexigua.watermelon.main.ui.setting.entity

class SettingItemEntity(
    val icon: Int,
    val itemName: String,
    val tag: String
) {
    companion object {

        // 隐私保护协议
        const val PRIVACY = "privacy"

        // 个性化
        const val PERSONALIZED = "Personalized"

        // 意见反馈
        const val FEEDBACK = "feedback"

        // 注销
        const val ACCOUNT_CANCEL = "AccountCancel"

        // 实名认证
        const val AUTHENTICATION = "authentication"

        // 键盘编辑
        const val KEYBOARD_EDIT = "keyboard_edit"

        const val KEYBOARD_SELECT = "keyboard_select"

        const val ABOUT_US = "about_us"
    }
}