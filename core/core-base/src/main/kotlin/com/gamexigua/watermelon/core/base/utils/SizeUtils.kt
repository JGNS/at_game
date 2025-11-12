package com.gamexigua.watermelon.core.base.utils

import android.content.Context
import me.jessyan.autosize.AutoSize
import me.jessyan.autosize.utils.AutoSizeUtils

object SizeUtils {
    fun dp2Px(context: Context, dp: Int): Int {
        return AutoSizeUtils.dp2px(context, dp.toFloat())
    }

    fun dp2Px(context: Context, dp: Float): Int {
        return AutoSizeUtils.dp2px(context, dp)
    }
}

