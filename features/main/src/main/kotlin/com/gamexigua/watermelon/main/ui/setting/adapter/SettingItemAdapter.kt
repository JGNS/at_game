package com.gamexigua.watermelon.main.ui.setting.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.ui.setting.entity.SettingItemEntity

class SettingItemAdapter(settingItemEntitys: MutableList<SettingItemEntity>) :
    BaseQuickAdapter<SettingItemEntity, QuickViewHolder>(settingItemEntitys) {

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: SettingItemEntity?) {
        val textView = holder.getView<TextView>(R.id.text_view)
        textView.text = item?.itemName
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_system_setting, parent)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is QuickViewHolder) {
            holder.getView<TextView>(R.id.text_view).text = null
        }
    }
}
