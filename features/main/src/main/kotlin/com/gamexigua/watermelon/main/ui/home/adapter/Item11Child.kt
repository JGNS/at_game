package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import coil.transform.RoundedCornersTransformation
import com.chad.library.adapter.base.BaseQuickAdapter
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.ItemHome11ChildBinding
import com.gamexigua.watermelon.main.databinding.ItemHome11VpItemBinding
import com.zhpan.bannerview.BaseBannerAdapter
import com.zhpan.bannerview.BaseViewHolder

/**
 * 排行榜top10
 * 整个item 11 最外层的adapter
 * 结构是
 * ViewGroup
 * --> BannerViewPager
 *     --> RecyclerView
 */
/**
 * item 11 中 Banner 的adapter
 */
class Item11Child : BaseBannerAdapter<List<SpareadRecords>>() {

    class VH(
        val binding: ItemHome11VpItemBinding,
    ) : BaseViewHolder<List<SpareadRecords>>(binding.root) {

        init {
            val multiItem11ChildAdapter = Item11BannerChild()
            binding.recyclerView.apply {
                layoutManager = LinearLayoutManager(context)
                setHasFixedSize(true)
                isNestedScrollingEnabled = false
                if (itemDecorationCount == 0) {
                    addItemDecoration(object : RecyclerView.ItemDecoration() {
                        override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                            val childAdapterPosition = parent.getChildAdapterPosition(view)
                            outRect.left = SizeUtils.dp2Px(view.context, 0)
                            if (childAdapterPosition != state.itemCount - 1) {
                                outRect.bottom = SizeUtils.dp2Px(view.context, 13)
                            }
                        }
                    })
                }
                adapter = multiItem11ChildAdapter
            }
        }
    }

    override fun createViewHolder(parent: ViewGroup, itemView: View, viewType: Int): BaseViewHolder<List<SpareadRecords>> {
        return VH(ItemHome11VpItemBinding.bind(itemView))
    }

    override fun bindData(holder: BaseViewHolder<List<SpareadRecords>>?, data: List<SpareadRecords>, position: Int, pageSize: Int) {
        if (holder is VH) {
            val adapter = holder.binding.recyclerView.adapter

            val parseData = data.map { spareadRecords ->
                Item11BannerChildData(position, spareadRecords)
            }

            (adapter as? Item11BannerChild)?.submitList(parseData)
        }
    }

    override fun getLayoutId(viewType: Int): Int {
        return R.layout.item_home_11_vp_item
    }
}

/**
 * item 11 中 Banner 中 RecyclerView 的 adapter
 */
class Item11BannerChild : BaseQuickAdapter<Item11BannerChildData, Item11BannerChild.VH>() {

    class VH(val binding: ItemHome11ChildBinding) : RecyclerView.ViewHolder(binding.root) {
        val icon = binding.ivGameIcon
        val name = binding.tvGameName
        val desc = binding.tvGameDesc
        val ivRank = binding.idImageRank
    }

    override fun onBindViewHolder(holder: VH, position: Int, item: Item11BannerChildData?) {
        val game = item?.data?.game ?: return
        holder.icon.load(game.picVertical) {
            val radius = SizeUtils.dp2Px(context, 5)
            transformations(RoundedCornersTransformation(radius.toFloat()))
        }

        holder.name.text = game.name
        holder.desc.text = game.gameIntroduction1

        holder.binding.root.setOnClickListener {
//            GameDetailServiceProvider.toGameDetail(holder.binding.root.context, game.ID ?: 0)
        }

        val rankPosition = item.position * 5 + position + 1

        // 获取排名资源文件
        val rankImage = getDrawableResByName(context, "img_home_top_${rankPosition}")
        holder.ivRank.setImageResource(rankImage)
    }

    private fun getDrawableResByName(context: Context, imgName: String): Int {
        return context.resources.getIdentifier(imgName, "mipmap", context.packageName)
    }

    override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHome11ChildBinding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is VH) {
            holder.icon.dispose()
            holder.name.text = null
            holder.desc.text = null
            holder.binding.root.setOnClickListener(null)
        }
    }
}

data class Item11BannerChildData(
    var position: Int,
    var data: SpareadRecords
)