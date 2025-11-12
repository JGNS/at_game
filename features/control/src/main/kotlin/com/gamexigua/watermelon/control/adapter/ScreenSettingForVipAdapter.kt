package com.gamexigua.watermelon.control.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.core.res.R as ResR
import com.gamexigua.watermelon.control.data.bean.ScreenSettingForVipBean

class ScreenSettingForVipAdapter : BaseQuickAdapter<ScreenSettingForVipBean, QuickViewHolder>() {

    /**
     * 选择的位置(-1则代表默认没有选中，0代表默认选中第一个)
     */
    private var selPosition = 0

    /**
     * 临时记录上次选择的位置
     */
    private var temp = -1

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: ScreenSettingForVipBean?) {
        holder.getView<TextView>(R.id.setting_title).apply {
            text = item?.title

            if (position == selPosition) {
                setTextColor(ContextCompat.getColor(context, ResR.color.white))
            } else {
                setTextColor(ContextCompat.getColor(context, ResR.color.color_223146))
            }
        }

        holder.itemView.isSelected = holder.layoutPosition == selPosition

        holder.getView<TextView>(R.id.setting_vip_state).apply {
            showVipIndex(this, item?.level ?: 0)
        }
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_screen_setting_for_vip_list, parent)
    }

    private fun showVipIndex(view: TextView, level: Int) {
        when (level) {
            3 -> {
                view.setTextColor(ContextCompat.getColor(context, ResR.color.color_F5D69F))
                view.setBackgroundResource(R.drawable.shape_svip_index)
                view.text = context.getString(ResR.string.svip)
                view.visibility = View.VISIBLE
            }

            2 -> {
                view.setTextColor(ContextCompat.getColor(context, ResR.color.color_35))
                view.setBackgroundResource(R.drawable.shape_vip_index)
                view.text = context.getString(ResR.string.vip)
                view.visibility = View.VISIBLE
            }

            else -> {
                view.visibility = View.GONE
            }
        }
    }

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: ScreenSettingForVipBean?, payloads: List<Any>) {
        if (payloads.isNotEmpty()) {
            if (position == selPosition) {
                holder.itemView.isSelected = true
                holder.setTextColor(R.id.setting_title, ContextCompat.getColor(context, ResR.color.white))
            } else {
                holder.itemView.isSelected = false
                holder.setTextColor(R.id.setting_title, ContextCompat.getColor(context, ResR.color.color_223146))
            }
        }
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