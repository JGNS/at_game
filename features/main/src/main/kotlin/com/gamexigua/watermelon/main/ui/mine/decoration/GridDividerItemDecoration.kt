package com.gamexigua.watermelon.main.ui.mine.decoration

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class GridDividerItemDecoration(
    private val spanCount: Int,
    private val spacing: Int
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect, view: View,
        parent: RecyclerView, state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view) // 当前 item 位置
        val column = position % spanCount // 当前列

        // 计算左右间距
        outRect.left = spacing - column * spacing / spanCount
        outRect.right = (column + 1) * spacing / spanCount

        // 顶部间距（第一行不加）
        if (position >= spanCount) {
            outRect.top = spacing
        }
    }
}
