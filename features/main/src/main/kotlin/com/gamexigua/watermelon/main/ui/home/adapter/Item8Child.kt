package com.gamexigua.watermelon.main.ui.home.adapter

import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import coil.dispose
import coil.load
import coil.transform.RoundedCornersTransformation
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.common.constant.PayEntranceType
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.ItemHome8ChildBinding
import com.zhpan.bannerview.BaseBannerAdapter
import com.zhpan.bannerview.BaseViewHolder

class Item8Child : BaseBannerAdapter<Any>() {

    class VH(val binding: ItemHome8ChildBinding) : BaseViewHolder<Any>(binding.root) {
        val name = binding.tvGameName
        val desc = binding.tvGameDescription
        val imageView = binding.imageView
    }

    override fun bindData(holder: BaseViewHolder<Any>, data: Any, position: Int, pageSize: Int) {
        if (holder is VH) {
            if (data is SpareadRecords) {
                setSpareadRecords(data, holder)
            } else if (data is PayEntranceAppBean) {
                setPayEntranceAppBean(data, holder)
            }
        }
    }

    override fun createViewHolder(parent: ViewGroup, itemView: View, viewType: Int): BaseViewHolder<Any> {
        return VH(ItemHome8ChildBinding.bind(itemView))
    }

    override fun getLayoutId(viewType: Int): Int {
        return R.layout.item_home_8_child
    }

    override fun onViewRecycled(holder: BaseViewHolder<Any>) {
        if (holder is VH) {
            holder.name.text = null
            holder.desc.text = null
            holder.imageView.dispose()
            holder.binding.root.setOnClickListener(null)
        }
    }

    private fun setSpareadRecords(data: SpareadRecords, holder: VH) {
        holder.imageView.load(data.gamePic)

        holder.name.apply {
            text = data.game?.name
            textSize = 16f
            setTextColor(ContextCompat.getColor(context, com.gamexigua.watermelon.core.res.R.color.white))
            setTypeface(null, Typeface.BOLD)
        }

        holder.desc.apply {
            text = data.game?.gameIntroduction1
            textSize = 12f
            setTextColor(ContextCompat.getColor(context, com.gamexigua.watermelon.core.res.R.color.color_65_white))
        }

        holder.binding.root.setOnClickListener {
//            GameDetailServiceProvider.toGameDetail(holder.binding.root.context, data.game?.ID ?: 0)
        }
    }

    private fun setPayEntranceAppBean(payEntranceAppBean: PayEntranceAppBean, holder: VH) {
        val imageUrl = payEntranceAppBean.url
        holder.imageView.load(imageUrl)
        holder.name.text = ""
        holder.desc.text = ""

        holder.binding.root.setOnClickListener {
            // 点击了广告位
            when (payEntranceAppBean.payKind) {
                PayEntranceType.WEB -> {
                    toWebPage(payEntranceAppBean)
                }
            }
        }
    }
}