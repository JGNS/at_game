package com.gamexigua.watermelon.control.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.core.res.R as ResR
import com.gamexigua.watermelon.control.data.bean.ResolutionBean
import com.gamexigua.watermelon.control.data.bean.ScreenSettingForVipBean

class ResolutionSettingAdapter : BaseQuickAdapter<ResolutionBean, QuickViewHolder>() {

    /**
     * 选择的位置(-1则代表默认没有选中，0代表默认选中第一个)
     */
    var selPosition = 0

    /**
     * 临时记录上次选择的位置
     */
    private var temp = -1

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: ResolutionBean?) {
        holder.getView<TextView>(R.id.title).apply {
            text = item?.title

            if (position == selPosition) {
                setTextColor(ContextCompat.getColor(context, ResR.color.white))
            } else {
                setTextColor(ContextCompat.getColor(context, ResR.color.color_223146))
            }
        }

        holder.itemView.isSelected = holder.layoutPosition == selPosition
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_resolution_setting_list, parent)
    }

    fun setItemSelect(position: Int) {
        //将旧的位置保存下来，用于后面把旧的位置颜色变回来
        temp = selPosition
        //设置新的位置
        selPosition = position
        //更新旧位置
        notifyItemChanged(temp, 1)
        notifyItemChanged(selPosition, 1)
    }
}