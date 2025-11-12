package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.main.databinding.ItemHome4Binding

/**
 * 更多推荐，游戏万花筒
 */
class Item4 : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, Item4.VH> {

    inner class VH(val binding: ItemHome4Binding) : RecyclerView.ViewHolder(binding.root) {
        val bigImg = binding.ivGameBigImg
        val name = binding.tvGameName
        val desc = binding.tvGameDesc
    }

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        val game = item?.spareadRecord?.game ?: return

        holder.bigImg.load(game.logoDetail)
        holder.name.text = game.name
        holder.desc.text = game.gameIntroduction1

        holder.binding.root.setOnClickListener {
//            GameDetailServiceProvider.toGameDetail(holder.binding.root.context, game.ID ?: 0)
        }
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHome4Binding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is VH) {
            holder.bigImg.dispose()
            holder.name.text = null
            holder.desc.text = null
            holder.binding.root.setOnClickListener(null)
        }
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }
}