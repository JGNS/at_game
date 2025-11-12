package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.game.GameRecord
import com.gamexigua.watermelon.main.R

class PlayedGamesAdapter : BaseQuickAdapter<GameRecord, QuickViewHolder>() {

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: GameRecord?) {
        val imageView = holder.getView<ImageView>(R.id.image_view)
        imageView.load(item?.coverImage) {
            val radius = SizeUtils.dp2Px(context, 8)
            transformations(RoundedCornersTransformation(radius.toFloat()))
        }
        imageView.setOnClickListener {
            item?.let { gameRecord ->
                GameDetailServiceProvider.toGameDetail(context, gameRecord.gameID)
            }
        }
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {
        return QuickViewHolder(R.layout.item_mine_new_play, parent)
    }
}

