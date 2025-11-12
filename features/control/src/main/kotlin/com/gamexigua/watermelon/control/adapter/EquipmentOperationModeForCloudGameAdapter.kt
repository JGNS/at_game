package com.gamexigua.watermelon.control.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.core.res.R as ResR
import com.gamexigua.watermelon.control.data.bean.EquipmentOperationModeBean

class EquipmentOperationModeForCloudGameAdapter(
    private var selPosition: Int = -1
) : BaseQuickAdapter<EquipmentOperationModeBean, QuickViewHolder>() {

    /**
     * 临时记录上次选择的位置
     */
    private var temp = -1

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: EquipmentOperationModeBean?) {
        holder.getView<ImageView>(R.id.image).apply {
            item?.iconId?.let { iconId ->
                setBackgroundResource(iconId)
            }
        }

        holder.getView<TextView>(R.id.title).apply {
            text = item?.titleInfo

            if (position == selPosition) {
                setTextColor(ContextCompat.getColor(context, ResR.color.white))
            } else {
                setTextColor(ContextCompat.getColor(context, ResR.color.color_223146))
            }
        }

        holder.itemView.isSelected = holder.layoutPosition == selPosition
    }

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: EquipmentOperationModeBean?, payloads: List<Any>) {
        if (payloads.isNotEmpty()) {

            if (selPosition == position) {
                holder.itemView.isSelected = true
                holder.setTextColor(R.id.title, ContextCompat.getColor(context, ResR.color.white))
            } else {
                holder.itemView.isSelected = false
                holder.setTextColor(R.id.title, ContextCompat.getColor(context, ResR.color.color_223146))
            }
        }
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_equipment_operation_mode_for_cloud_game_list, parent)
    }

    fun setSelect(position: Int) {
        temp = selPosition
        selPosition = position

        notifyItemChanged(temp, 1)
        notifyItemChanged(selPosition, 1)
    }
}