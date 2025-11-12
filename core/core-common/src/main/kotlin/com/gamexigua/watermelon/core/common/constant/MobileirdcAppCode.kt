package com.gamexigua.watermelon.core.common.constant

object MobileirdcAppCode {

    const val REQUEST_KPY = 888

    // 进入后台自动退出
    const val RESULT_ON_BACKGROUND = 999

    // 暂时离开
    const val RESULT_ON_LEAVE_TEMPORARILY = 1000

    // 下机结算
    const val RESULT_ON_GET_OFF = 998
    const val RESULT_RE_TRY_FAILED = 997
    const val RESULT_JANUS_AUTO_CLOSE = 996

    // 长时间未操作，自动下机
    const val TOO_LONG_NOT_CONTROL = 993

    // 挂机退出
    const val RESULT_HANG_UP = 995

    // 异常退出
    const val RESULT_ABNORMAL_EXIT = 996
    const val RESULT_INSUFFICIENT_BALANCE = 994
    const val RESULT_ON_GET_OFF_LESS_THAN_THREE_MINUTES = 992
}