package com.gamexigua.watermelon.main.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.game.GameItem
import com.gamexigua.watermelon.main.databinding.ItemGameBannerBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class HorRvAdapter(
    private val items: List<GameItem>
) : RecyclerView.Adapter<HorRvAdapter.BannerViewHolder>() {

    inner class BannerViewHolder(val binding: ItemGameBannerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val binding = ItemGameBannerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        val item = items[position % items.size] // 无限循环用
        with(holder.binding) {
            ivCover.load(item.coverImage) {
                crossfade(true)
                transformations(RoundedCornersTransformation(20f))
            }
//            tvDate.text = SimpleDateFormat("yyyy-MM-dd 发布", Locale.CHINA)
//                .format(Date(item.publishTime))
            tvName.text = item.gameName
            tvTags.text = item.tags?.joinToString(" · ") ?: ""
            ivCover.setOnClickListener {
                GameDetailServiceProvider.toGameDetail(root.context, item.gameID)
            }
        }
    }

    override fun getItemCount(): Int = Int.MAX_VALUE // 无限循环
}
