package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import coil.transform.RoundedCornersTransformation
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.main.databinding.ItemHome9Binding

class Item9 : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, Item9.VH> {

    class VH(val binding: ItemHome9Binding) : RecyclerView.ViewHolder(binding.root) {
        val icon = binding.ivGameIcon
        val name = binding.tvGameName
    }

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        val game = item?.spareadRecord?.game ?: return
        val context = holder.binding.root.context

        holder.icon.load(game.logoDetail) {
            val radius = SizeUtils.dp2Px(context, 5)
            transformations(RoundedCornersTransformation(radius.toFloat()))
        }

        holder.name.text = game.name

        holder.binding.root.setOnClickListener {
//            GameDetailServiceProvider.toGameDetail(holder.binding.root.context, game.ID ?: 0)
        }
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHome9Binding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is VH) {
            holder.icon.dispose()
            holder.name.text = null
        }
    }
}