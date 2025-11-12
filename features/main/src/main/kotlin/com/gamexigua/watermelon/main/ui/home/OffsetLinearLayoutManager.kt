package com.gamexigua.watermelon.main.ui.home

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import com.chad.library.adapter.base.layoutmanager.QuickGridLayoutManager

class OffsetLinearLayoutManager(
    context: Context, spanCount: Int
) : QuickGridLayoutManager(context, spanCount) {

    private val heightMap = HashMap<Int, Int>()

    override fun onLayoutCompleted(state: RecyclerView.State?) {
        super.onLayoutCompleted(state)
        val firstVisible = findFirstVisibleItemPosition()
        val lastVisible = findLastVisibleItemPosition()
        if (firstVisible >= 0 && lastVisible >= 0 && lastVisible >= firstVisible) {
            for (i in firstVisible until lastVisible) {
                getChildAt(i)?.let {
                    val layoutParams = it.layoutParams as LayoutParams
                    if (layoutParams.spanIndex == 0) { //每行的最左边一个，一行只累加一个高度
                        heightMap[i] = it.height
                    } else {
                        heightMap[i] = 0
                    }
                }
            }
        }
    }

    override fun computeVerticalScrollOffset(state: RecyclerView.State): Int {
        if (childCount == 0) return 0
        return try {
            val firstVisiblePosition = findFirstVisibleItemPosition()
            val viewByPosition = findViewByPosition(firstVisiblePosition)
            var offset = 0
            for (i in 0 until firstVisiblePosition) {
                offset += heightMap[i] ?: 0
            }
            offset -= viewByPosition?.top ?: 0
            offset
        } catch (e: Exception) {
            0
        }
    }
}