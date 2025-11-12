package com.gamexigua.watermelon.core.base.utils

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

/**
 * 去除 Viewpage2 滑动到底部的阴影
 */
fun ViewPager2.setOverScrollNever() {
    runCatching {
        val declaredField = javaClass.getDeclaredField("mRecyclerView")
        declaredField.isAccessible = true
        val recyclerView = declaredField.get(this) as? RecyclerView
        recyclerView?.overScrollMode = View.OVER_SCROLL_NEVER
    }
}