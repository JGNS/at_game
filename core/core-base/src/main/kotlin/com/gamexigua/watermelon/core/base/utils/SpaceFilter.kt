package com.gamexigua.watermelon.core.base.utils

import android.text.InputFilter
import android.text.Spanned

class SpaceFilter : InputFilter {
    override fun filter(
        source: CharSequence?,
        start: Int,
        end: Int,
        dest: Spanned?,
        dstart: Int,
        dend: Int
    ): CharSequence? {
        return if (source == " ") {
            ""
        } else {
            null
        }
    }
}