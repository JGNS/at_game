package com.gamexigua.watermelon.main.ui.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.core.model.game.GameType
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.core.res.R as ResR

class GameLibraryTypeAdapter : BaseQuickAdapter<String, QuickViewHolder>() {

    private val DEFAULT_SELECT = 0
    private var selectIndex = DEFAULT_SELECT

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: String?) {
        val typeName = holder.getView<TextView>(R.id.text_view)
        typeName.text = item
        typeName.textSize = 14f
        holder.setVisible(R.id.iv_tag, position == selectIndex)

        typeName.setTextColor(
            if (position == selectIndex) {
                ContextCompat.getColor(context, ResR.color.color_6def79)
            } else {
                ContextCompat.getColor(context, ResR.color.color_8f8f91)
            }
        )

        typeName.paint.isFakeBoldText = position == selectIndex
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_game_library_left, parent)
    }

    fun setSelectIndex(index: Int): Boolean {
        if (index == selectIndex) {
            return false
        }

        notifyItemChanged(selectIndex, 0)
        selectIndex = index
        notifyItemChanged(index, 1)

        return true
    }

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: String?, payloads: List<Any>) {
        val textView = holder.getView<TextView>(R.id.text_view)
        if (payloads.isNotEmpty()) {
            for (payload in payloads) {
                if (payload == 0) {
                    holder.setVisible(R.id.iv_tag, false)
                    textView.setTextColor(ContextCompat.getColor(context, ResR.color.color_8f8f91))
                    textView.paint.isFakeBoldText = false
                } else if (payload == 1) {
                    holder.setVisible(R.id.iv_tag, true)
                    textView.setTextColor(ContextCompat.getColor(context, ResR.color.color_6def79))
                    textView.paint.isFakeBoldText = true
                }
            }
        }
    }
}
