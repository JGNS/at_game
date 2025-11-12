package com.gamexigua.watermelon.main.ui.mine.entity

class MineItemEntity(
    val icon: Int,
    val itemName: String,
    val tag: String,
    var showRedBadge: Boolean = false,
) {
    companion object {

        // 道具商城
        const val CARD_MALL = "card_mall"

        // 兑换码
        const val REDEMPTION_CODE = "redemption_code"

        // 意见反馈
        const val FEEDBACK = "feedback"

        // 关于我们
        const val TAG_ABOUT_ME = "about_me"

        // 专属客服
        const val TAG_KF = "kf"

        // 注销账号
        const val TAG_LOGOUT = "LOGOUT"

        // 退出登录
        const val TAG_EXIT_LOGIN = "exit_login"

        // 系统设置
        const val TAG_SYSTEM_SETTING = "system_setting"

        // 任务中心
        const val TASK_CENTER = "task_center"

        const val CONTACT_CUSTOMER_SERVICE = "contact_customer_service"

        // 测试页面
        const val TAG_TEST = "test"

        // 胖哒币
        const val TAG_PANGDA_COIN = "pangda_coin"
    }
}