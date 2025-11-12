package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.base.utils.setOverScrollNever
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.main.databinding.ItemHome11Binding
import com.zhpan.bannerview.BannerViewPager

@Suppress("UNCHECKED_CAST")
class Item11 : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, Item11.VH> {

    class VH(binding: ItemHome11Binding) : RecyclerView.ViewHolder(binding.root) {
        val bannerViewPager: BannerViewPager<List<SpareadRecords>> = binding.bannerViewPager as BannerViewPager<List<SpareadRecords>>

        init {
            bannerViewPager
                .setCanLoop(false)
                .setOrientation(ViewPager2.ORIENTATION_HORIZONTAL)
                .setIndicatorVisibility(View.GONE)
                .setAdapter(Item11Child())
                .setPageMargin(0)
                .setRevealWidth(0, SizeUtils.dp2Px(binding.root.context, 80))
                .create()

            (bannerViewPager.getChildAt(0) as? ViewPager2)?.setOverScrollNever()
        }
    }

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        val spareadRecords = item?.spareadRecords ?: arrayListOf()
        // 将一个 list 数据，分成拆分成list<List<>> ,其中每个list 只有十个元素
        val list = arrayListOf<List<SpareadRecords>>()
        val size = spareadRecords.size
        val count = size / 5
        if (count > 0) {
            for (i in 0 until count) {
                val subList = spareadRecords.subList(i * 5, (i + 1) * 5)
                list.add(subList)
            }
        }

        // 因为可能会出现 1-4 或者 6-9 个元素的情况，所以需要判断
        if (size % 5 != 0) {
            val element = spareadRecords.subList(count * 5, spareadRecords.size)
            list.add(element)
        }

        holder.bannerViewPager.refreshData(list)
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHome11Binding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }
}