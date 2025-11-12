package com.gamexigua.watermelon.main.ui.adapter

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import coil.load
import coil.transform.RoundedCornersTransformation
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.model.game.GameInfo
import com.gamexigua.watermelon.main.R
import com.noober.background.drawable.DrawableCreator
import com.noober.background.view.BLTextView
import com.gamexigua.watermelon.core.res.R as ResR

class GameLibraryItemAdapter : BaseQuickAdapter<GameInfo, QuickViewHolder>() {

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: GameInfo?) {
        val tvGameName = holder.getView<TextView>(R.id.tv_game_name)
        tvGameName.text = item?.name
        tvGameName.textSize = 15f

        holder.getView<ImageView>(R.id.iv_game_logo).load(item?.logo) {
            val radius = SizeUtils.dp2Px(context, 10f)
            transformations(RoundedCornersTransformation(radius.toFloat()))
        }

        holder.setText(R.id.tv_game_introduction, item?.keywords)

        val gameTags = item?.tags ?: emptyList()

        val layoutTags = holder.getView<LinearLayout>(R.id.layout_tag)

        var textView: BLTextView?
        layoutTags.removeAllViews()

        for (gameTag in gameTags) {
            textView = BLTextView(context)
            textView.text = gameTag
            textView.setTextColor(ContextCompat.getColor(context, ResR.color.color_b2b2b2))
            textView.textSize = 10f
            textView.gravity = Gravity.CENTER

            textView.background = DrawableCreator.Builder()
                .setCornersRadius(SizeUtils.dp2Px(context, 5f).toFloat())
                .setSolidColor(ContextCompat.getColor(context, ResR.color.color_202125))
                .build()

            val layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            layoutParams.setMargins(0, 0, SizeUtils.dp2Px(context, 3f), 0)

            textView.setPadding(
                SizeUtils.dp2Px(context, 8.5f),
                SizeUtils.dp2Px(context, 2f),
                SizeUtils.dp2Px(context, 8.5f),
                SizeUtils.dp2Px(context, 2f)
            )

            layoutTags.addView(textView, layoutParams)
        }
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {
        return QuickViewHolder(R.layout.item_game_library_right, parent)
    }
}