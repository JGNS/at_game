package com.gamexigua.watermelon.main.ui.mine.adapter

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
import com.gamexigua.watermelon.main.ui.mine.entity.MineItemEntity

class MineItemAdapter(mineItemEntitys: MutableList<MineItemEntity>) : BaseQuickAdapter<MineItemEntity, QuickViewHolder>(mineItemEntitys) {

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: MineItemEntity?) {
        val imageView = holder.getView<ImageView>(R.id.image_view)
        imageView.load(item?.icon)

        val textView = holder.getView<TextView>(R.id.text_view)
        textView.text = item?.itemName

        holder.setVisible(R.id.view_badge, item?.showRedBadge ?: false)
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_mine, parent)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is QuickViewHolder) {
            holder.getView<ImageView>(R.id.image_view).dispose()
            holder.getView<TextView>(R.id.text_view).text = null
        }
    }
}
