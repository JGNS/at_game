package com.gamexigua.watermelon.core.base.utils

import androidx.annotation.IntRange
import com.gamexigua.watermelon.core.base.BuildConfig

/**
 * Created by timmy on 2020/8/3.
 */
object Debugs {
    fun stackTrace(self: Any, @IntRange(from = 2) limit: Int = 3): String? {
        if (!BuildConfig.DEBUG) return null

        val result = StringBuilder()
        var length = 0

        for ((i, it) in Thread.currentThread().stackTrace.withIndex()) {
            if (i < 4 || it.methodName.contains("\$default")) continue
            if (length > 0) result.append(" <- ")
            if (self.javaClass.name != it.className) {
                result.append(it.className).append(".")
            }

            result.append(it.methodName.replace("\$app_debug", ""))
            length++
            if (length >= limit) break
        }
        return result.toString()
    }
}