package com.gamexigua.watermelon.main.ui.home.decoration

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.data.home.HomeEntity

class HomeItemDecoration : RecyclerView.ItemDecoration() {

    // item9 的第一条的 position
    private var firstItem9Position = -1

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        val itemViewType = parent.adapter?.getItemViewType(position)

        if (itemViewType == HomeEntity.ITEM_TYPE9) {
            // 判断上一条是否是 item_type9
            if (position > 0) {
                val prevItemViewType = parent.adapter?.getItemViewType(position - 1)
                if (prevItemViewType != HomeEntity.ITEM_TYPE9) {
                    // 因为上一个不是 item_type9，所以当前的 position 是第一条
                    firstItem9Position = position
                }

                val dp15 = SizeUtils.dp2Px(view.context, 15)
                val dp5 = SizeUtils.dp2Px(view.context, 5)
                var bottomSpace = dp15

                val itemCount = state.itemCount
                // 下面的逻辑是处理条目之间底部的间距
                if (position < itemCount - 2) {
                    // 预先取后面两个的item
                    if (position % 2 == 0) {
                        val pre2itemViewType = parent.adapter?.getItemViewType(position + 2)
                        if (pre2itemViewType != HomeEntity.ITEM_TYPE9) {
                            bottomSpace = 0
                        }
                    } else {
                        val preItemViewType = parent.adapter?.getItemViewType(position + 1)
                        if (preItemViewType != HomeEntity.ITEM_TYPE9) {
                            bottomSpace = 0
                        }
                    }
                }

                if ((position - firstItem9Position) % 2 == 0) {
                    outRect.set(dp15, 0, dp5, bottomSpace)
                } else {
                    outRect.set(dp5, 0, dp15, bottomSpace)
                }
            }
        }
    }
}