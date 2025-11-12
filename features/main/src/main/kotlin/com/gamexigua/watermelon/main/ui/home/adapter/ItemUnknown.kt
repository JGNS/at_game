package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.main.databinding.ItemUnknowBinding

class ItemUnknown : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, ItemUnknown.VH> {

    class VH(val binding: ItemUnknowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        holder.binding.textView.text = "${item?.spareadRecord?.spareadModule?.name}_${item?.spareadRecord?.spareadModule?.moduleType}"
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemUnknowBinding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }
}