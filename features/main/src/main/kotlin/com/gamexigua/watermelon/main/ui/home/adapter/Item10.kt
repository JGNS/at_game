package com.gamexigua.watermelon.main.ui.home.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.main.databinding.ItemHorizontalListBinding

class Item10 : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, Item10.VH> {

    class VH(binding: ItemHorizontalListBinding) : RecyclerView.ViewHolder(binding.root) {
        private val recyclerView = binding.recyclerView
        private val adapter = Item10Child(binding.root.context)

        init {
            val layoutManager = LinearLayoutManager(itemView.context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            if (recyclerView.itemDecorationCount == 0) {
                recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        val childAdapterPosition = parent.getChildAdapterPosition(view)
                        outRect.left = if (childAdapterPosition != 0) {
                            SizeUtils.dp2Px(view.context, 10)
                        } else {
                            SizeUtils.dp2Px(view.context, 15)
                        }

                        if (childAdapterPosition == state.itemCount - 1) {
                            outRect.right = SizeUtils.dp2Px(view.context, 15)
                        }
                    }
                })
            }
            recyclerView.setHasFixedSize(true)
            recyclerView.layoutManager = layoutManager
            recyclerView.adapter = adapter
        }

        @SuppressLint("NotifyDataSetChanged")
        fun setSpareadRecords(posts: List<SpareadRecords>) {
            adapter.setSpareadRecords(posts)
            adapter.notifyDataSetChanged()
        }
    }

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        holder.setSpareadRecords(item?.spareadRecords ?: arrayListOf())
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHorizontalListBinding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }
}