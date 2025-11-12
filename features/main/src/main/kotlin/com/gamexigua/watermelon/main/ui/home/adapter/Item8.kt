package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat.getColor
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.base.utils.setOverScrollNever
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.main.databinding.ItemHome8Binding
import com.orhanobut.logger.Logger
import com.zhpan.bannerview.BannerViewPager
import com.zhpan.bannerview.constants.IndicatorGravity
import com.zhpan.indicator.enums.IndicatorSlideMode
import com.zhpan.indicator.enums.IndicatorStyle
import com.gamexigua.watermelon.core.res.R as CoreResR

/**
 * 首页顶部的 banner
 */
class Item8(private val fragmentLifecycle: Lifecycle) : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, Item8.VH> {

    class VH(val binding: ItemHome8Binding) : RecyclerView.ViewHolder(binding.root) {
        val bannerViewPager: BannerViewPager<Any> = binding.bannerViewPager as BannerViewPager<Any>

        init {
            val context = binding.root.context
            val indicatorWidth = SizeUtils.dp2Px(context, 4)
            binding.bannerViewPager
                .setCanLoop(true)
                .setOrientation(ViewPager2.ORIENTATION_HORIZONTAL)
                .setPageMargin(SizeUtils.dp2Px(context, 15f))
                .setRevealWidth(SizeUtils.dp2Px(context, 0))
                .setIndicatorStyle(IndicatorStyle.ROUND_RECT)
                .setIndicatorSliderGap(SizeUtils.dp2Px(context, 3.5f))
                .setIndicatorSlideMode(IndicatorSlideMode.NORMAL)
                .setIndicatorHeight(indicatorWidth)
                .setIndicatorSliderColor(
                    getColor(context, CoreResR.color.color_40_white),
                    getColor(context, CoreResR.color.white)
                )
                .setIndicatorSliderWidth(SizeUtils.dp2Px(context, 10), indicatorWidth)
                .setIndicatorGravity(IndicatorGravity.END)
                .setIndicatorMargin(0, 0, SizeUtils.dp2Px(context, 28f), SizeUtils.dp2Px(context, 20))
                .setAdapter(Item8Child())
                .setInterval(3000)
                .setScrollDuration(500)
                .create()

            // 去除 Viewpage2 滑动到底部的阴影
            (binding.bannerViewPager.getChildAt(0) as? ViewPager2)?.setOverScrollNever()
        }
    }

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        if (item == null) {
            return
        }

        holder.bannerViewPager.registerLifecycleObserver(fragmentLifecycle)

        val bannerData = mutableListOf<Any>()

        bannerData.addAll(item.payEntranceAppBean ?: arrayListOf<Any>())
        bannerData.addAll(item.spareadRecords ?: arrayListOf<Any>())

        bannerData.sortBy { any ->
            var sortIndex = 0

            if (any is SpareadRecords) {
                sortIndex = any.index ?: 0
            } else if (any is PayEntranceAppBean) {
                sortIndex = any.sort
            }

            return@sortBy sortIndex
        }

        holder.bannerViewPager.refreshData(bannerData)
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        if (holder is VH) {
            // 停止
            holder.binding.bannerViewPager.startLoop()
        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        if (holder is VH) {
            // 停止
            holder.binding.bannerViewPager.stopLoop()
            holder.bannerViewPager.removeLifecycleObserver(fragmentLifecycle)
        }
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHome8Binding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }
}
