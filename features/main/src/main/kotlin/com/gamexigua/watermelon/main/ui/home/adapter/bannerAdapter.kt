package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.blankj.utilcode.util.ActivityUtils.startActivity
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.model.game.BannerBean
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.databinding.ItemHome8Binding
import com.gamexigua.watermelon.main.databinding.ItemHome8ChildBinding
import com.zhpan.bannerview.BaseBannerAdapter
import com.zhpan.bannerview.BaseViewHolder

class BannerAdapter : BaseBannerAdapter<BannerBean>() {
    class VH(val binding: ItemHome8ChildBinding) : BaseViewHolder<BannerBean>(binding.root) {
        val imageView = binding.imageView
        val tvGameName = binding.tvGameName
        val tvGameDescription = binding.tvGameDescription
    }

    override fun bindData(
        holder: BaseViewHolder<BannerBean>,
        data: BannerBean?,
        position: Int,
        pageSize: Int
    ) {
        val vh = holder as VH
        data?.let {
            vh.imageView.load(data.promoImage)
            vh.binding.root.setOnClickListener {
                if (data.jumpType == "game" && !data.gameID.isNullOrEmpty())
                    GameDetailServiceProvider.toGameDetail(holder.binding.root.context, data.gameID)
                else if (data.jumpType == "url" && !data.jumpUrl.isNullOrEmpty()) {
//                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(data.jumpUrl))
//                    startActivity(intent)
                }
            }
            vh.tvGameName.text = data.bannerName
//        vh.tvGameDescription.text = data?.gameDescription
        }

    }


    override fun createViewHolder(
        parent: ViewGroup,
        itemView: View,
        viewType: Int
    ): BaseViewHolder<BannerBean> {
        return VH(ItemHome8ChildBinding.bind(itemView))
    }

    override fun getLayoutId(viewType: Int): Int {
        return com.gamexigua.watermelon.main.R.layout.item_home_8_child
    }
}


