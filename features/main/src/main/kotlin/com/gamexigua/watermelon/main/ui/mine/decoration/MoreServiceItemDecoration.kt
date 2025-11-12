package com.gamexigua.watermelon.main.ui.mine.decoration

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.main.R

class MoreServiceItemDecoration(val context: Context) : RecyclerView.ItemDecoration() {
    private var mDivider: Drawable = ContextCompat.getDrawable(context, R.drawable.custom_divider)!!

    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val left = parent.paddingLeft + SizeUtils.dp2Px(context, 15f)
        val right = parent.width - parent.paddingRight - SizeUtils.dp2Px(context, 15f)

        val childCount = parent.childCount
        
        // 为每个可见的 item 绘制分割线（包括最后一个）
        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            if (child != null) {
                val layoutParams = child.layoutParams as RecyclerView.LayoutParams
                val top = child.bottom + layoutParams.bottomMargin
                val bottom = top + mDivider.intrinsicHeight
                mDivider.setBounds(left, top, right, bottom)
                mDivider.draw(c)
            }
        }
    }

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) {
            super.getItemOffsets(outRect, view, parent, state)
            return
        }

        outRect.left = SizeUtils.dp2Px(context, 15f)
        outRect.right = SizeUtils.dp2Px(context, 15f)
        outRect.bottom = mDivider.intrinsicHeight
    }
}