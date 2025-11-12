package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import coil.transform.RoundedCornersTransformation
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.ItemHome10ChildBinding

class Item10Child(val context: Context) : RecyclerView.Adapter<Item10Child.ViewHolder>() {

    private var spareadRecords = emptyList<SpareadRecords>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_home_10_child, parent, false)
        return ViewHolder(ItemHome10ChildBinding.bind(view))
    }

    override fun getItemCount(): Int {
        return spareadRecords.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val spareadRecords = spareadRecords[position]
        holder.icon.load(spareadRecords.game?.picVertical) {
            val radius = SizeUtils.dp2Px(context, 7)
            transformations(RoundedCornersTransformation(radius.toFloat()))
        }

        holder.name.text = spareadRecords.game?.name

        holder.binding.root.setOnClickListener {
//            GameDetailServiceProvider.toGameDetail(holder.binding.root.context, spareadRecords.game?.ID ?: 0)
        }
    }

    fun setSpareadRecords(posts: List<SpareadRecords>) {
        this.spareadRecords = posts
    }

    class ViewHolder(val binding: ItemHome10ChildBinding) : RecyclerView.ViewHolder(binding.root) {
        val icon = binding.ivGameIcon
        val name = binding.tvGameName
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        holder.icon.dispose()
        holder.name.text = null
        holder.binding.root.setOnClickListener(null)
    }
}
