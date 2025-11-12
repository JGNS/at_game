package com.gamexigua.watermelon.main.ui.mine.decoration

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SpaceItemDecoration(
    private val space: Int,               // item 之间的间距
    private val edgeSpace: Int = space    // 边缘间距（第一个和最后一个）
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val itemCount = state.itemCount
        val layoutManager = parent.layoutManager

        if (layoutManager is LinearLayoutManager) {
            if (layoutManager.orientation == LinearLayoutManager.VERTICAL) {
                // 垂直方向的间距设置
                when (position) {
                    0 -> outRect.top = edgeSpace
                    itemCount - 1 -> outRect.bottom = edgeSpace
                }
                outRect.bottom = space
                outRect.left = edgeSpace
                outRect.right = edgeSpace
            } else {
                // 水平方向的间距设置
                when (position) {
                    0 -> outRect.left = edgeSpace
                    itemCount - 1 -> outRect.right = edgeSpace
                }
                outRect.right = space
                outRect.top = edgeSpace
                outRect.bottom = edgeSpace
            }
        }
    }
}
