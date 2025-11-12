package com.gamexigua.watermelon.core.base.utils

import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

/**
 * activity 悬浮球通用配置
 *
 * 1. 开关
 * 2. 套餐
 */
object SuspensionWindowConfig {

    const val TAG = "suspension_window"

    var showActivityFloatAd = true

    var payEntranceAppBean: PayEntranceAppBean? = null

    fun clear() {
        showActivityFloatAd = true
        payEntranceAppBean = null
    }
}