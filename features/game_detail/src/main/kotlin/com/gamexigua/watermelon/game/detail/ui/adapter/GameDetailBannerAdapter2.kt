package com.gamexigua.watermelon.detail.ui.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import coil.load
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.google.android.material.card.MaterialCardView
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.model.LogoDetail2
import com.gamexigua.watermelon.detail.R

class GameDetailBannerAdapter2 : BaseQuickAdapter<LogoDetail2, QuickViewHolder>() {

    private var selectPosition = 0
    val PAYLOAD_SELECT = 1
    val PAYLOAD_UN_SELECT = 2

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: LogoDetail2?) {
        val itemRootLayout = holder.getView<MaterialCardView>(R.id.item_root)
        val imageView = holder.getView<ImageView>(R.id.image_view)
        imageView.load(item?.url)

        if (selectPosition != position) {
            itemRootLayout.strokeWidth = 0
        } else {
            itemRootLayout.strokeWidth = SizeUtils.dp2Px(context, 1)
        }
    }

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: LogoDetail2?, payloads: List<Any>) {
        if (payloads.isNotEmpty()) {
            val itemRootLayout = holder.getView<MaterialCardView>(R.id.item_root)
            for (payload in payloads) {
                if (payload == PAYLOAD_SELECT) {
                    itemRootLayout.strokeWidth = SizeUtils.dp2Px(context, 1)
                } else if (payload == PAYLOAD_UN_SELECT) {
                    itemRootLayout.strokeWidth = 0
                }
            }
        }
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
        return QuickViewHolder(R.layout.item_game_detail_image, parent)
    }

    fun setSelectPosition(position: Int) {
        if (position != selectPosition) {
            notifyItemChanged(selectPosition, PAYLOAD_UN_SELECT)
            notifyItemChanged(position, PAYLOAD_SELECT)
            this.selectPosition = position
        }
    }
}