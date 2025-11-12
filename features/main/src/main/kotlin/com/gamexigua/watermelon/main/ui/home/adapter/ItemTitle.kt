package com.gamexigua.watermelon.main.ui.home.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.main.BuildConfig
import com.gamexigua.watermelon.main.databinding.ItemCategoryBinding

class ItemTitle : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, ItemTitle.VH> {

    class VH(binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root) {
        val title = binding.title
    }

    @SuppressLint("SetTextI18n")
    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        val moduleName = item?.sectionTitle?.name
        if (BuildConfig.DEBUG) {
            val moduleType = item?.sectionTitle?.moduleType
            holder.title.text = "${moduleName}_${moduleType}"
        } else {
            holder.title.text = moduleName
        }
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemCategoryBinding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is VH) {
            holder.title.text = null
        }
    }
}