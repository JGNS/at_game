package com.gamexigua.watermelon.main.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.game.HotGameBean
import com.gamexigua.watermelon.main.databinding.ItemGameBinding

class HotGameAdapter(private val items: List<HotGameBean>) :
    RecyclerView.Adapter<HotGameAdapter.GameViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val binding = ItemGameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GameViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class GameViewHolder(val binding: ItemGameBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HotGameBean) {
            // 封面
            binding.ivCover.load(item.coverImage) {
                crossfade(true)
                transformations(RoundedCornersTransformation(16f))
            }
            // 左上角标签（这里写死了，也可以根据字段控制）
            binding.tvTag.text =
                if (item.gameType == 1) "用户" else if (item.gameType == 2) "Steam" else "Wegame"

            // 游戏名
            binding.tvTitle.text = item.name
            // 分类标签（把 tags list 拼接成 "A · B · C"）
            binding.tvCategories.text = item.tags?.joinToString(" · ") ?: ""

            binding.root.setOnClickListener {
                GameDetailServiceProvider.toGameDetail(binding.root.context, item.gameID)
            }
        }
    }
}