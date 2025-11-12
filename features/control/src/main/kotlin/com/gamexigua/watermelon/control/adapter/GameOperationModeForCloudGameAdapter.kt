package com.gamexigua.watermelon.control.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.control.data.bean.GameOperationModeBean
import com.gamexigua.watermelon.core.res.R as ResR

class GameOperationModeForCloudGameAdapter(
    // 0: 键盘 1: 手柄
    private var selPosition: Int
) : BaseQuickAdapter<GameOperationModeBean, QuickViewHolder>() {

    /**
     * 临时记录上次选择的位置
     */
    private var temp = -1

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: GameOperationModeBean?) {
        holder.getView<ImageView>(R.id.title_img).apply {
            setBackgroundResource(this, item?.imageId ?: 0)
        }

        holder.getView<TextView>(R.id.title).apply {
            text = item?.title

            if (position == selPosition) {
                setTextColor(ContextCompat.getColor(context, ResR.color.white))
            } else {
                setTextColor(ContextCompat.getColor(context, ResR.color.color_223146))
            }
        }

        holder.getView<View>(R.id.view1).apply {
            visibility = if (item?.isShowSetting == true) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        holder.getView<View>(R.id.view2).apply {
            visibility = if (item?.isShowSetting == true) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        holder.getView<View>(R.id.equipment_operation_mode_setting).apply {
            visibility = if (item?.isShowSetting == true) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        holder.itemView.isSelected = position == selPosition
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_game_operation_mode_for_cloud_game_list, parent)
    }

    private fun setBackgroundResource(view: ImageView, resId: Int) {
        if (resId == 0) {
            view.visibility = View.GONE
        } else {
            view.visibility = View.VISIBLE
            view.setBackgroundResource(resId)
        }
    }

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: GameOperationModeBean?, payloads: List<Any>) {
        if (payloads.isNotEmpty()) {
            if (position == selPosition) {
                holder.itemView.isSelected = true
                holder.setTextColor(R.id.title, ContextCompat.getColor(context, ResR.color.white))
            } else {
                holder.setTextColor(R.id.title, ContextCompat.getColor(context, ResR.color.color_223146))
                holder.itemView.isSelected = false
            }
        }
    }

    /**
     * 设置按钮是否支持点击
     */
    private fun setClickEnabled(isClick: Boolean, view: View) {
        if (isClick) {
            view.alpha = 1f
            view.isEnabled = true
        } else {
            view.alpha = 0.6f
            view.isEnabled = false
        }
    }

    fun select(position: Int) {
        //将旧的位置保存下来，用于后面把旧的位置颜色变回来
        temp = selPosition
        //设置新的位置
        selPosition = position

        notifyItemChanged(temp, 1)
        notifyItemChanged(selPosition, 1)
    }
}