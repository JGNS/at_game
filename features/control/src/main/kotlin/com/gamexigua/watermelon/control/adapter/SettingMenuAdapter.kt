package com.gamexigua.watermelon.control.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.control.data.bean.SettingMenuBean

class SettingMenuAdapter(settingMenuBean: MutableList<SettingMenuBean>) : BaseQuickAdapter<SettingMenuBean, QuickViewHolder>(settingMenuBean) {

    /**
     * 选择的位置(-1则代表默认没有选中，0代表默认选中第一个)
     */
    var selPosition = 0
        private set

    /**
     * 临时记录上次选择的位置
     */
    private var temp = -1

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: SettingMenuBean?) {
        (holder.itemView as? TextView)?.text = item?.title
        holder.itemView.isSelected = holder.layoutPosition == selPosition
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_setting_menu_list, parent)
    }


    fun setItemSelect(itemView: View, position: Int) {
        itemView.isSelected = true
        // 将旧的位置保存下来，用于后面把旧的位置颜色变回来
        temp = selPosition
        //设置新的位置
        selPosition = position
        notifyItemChanged(temp)
    }
}