package com.gamexigua.watermelon.main.ui.home.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.main.ui.home.GameLibraryFragment
import com.gamexigua.watermelon.main.ui.home.HomeFragment.Spars
import com.gamexigua.watermelon.main.ui.home.HomeGameFragment
import com.gamexigua.watermelon.main.ui.home.PlayedGamesFragment

/**
 * 首页承载云游戏页面的 item
 */
class HomeViewPageAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    private var spareads: List<Spars> = emptyList()

    override fun getItemCount(): Int {
        return spareads.size
    }

    override fun createFragment(position: Int): Fragment {
        val sparead = spareads[position]
        return when (sparead.text) {
            "游戏库" -> GameLibraryFragment.newInstance()
            "玩过" -> PlayedGamesFragment.newInstance()
            else -> HomeGameFragment.newInstance()
        }
    }

    fun refreshData(list: List<Spars>) {
        this.spareads = list
        notifyDataSetChanged()
    }

    override fun getItemId(position: Int): Long {
        return spareads[position].id.toLong()
    }

    override fun containsItem(itemId: Long): Boolean {
        return spareads.any { it.id.toLong() == itemId }
    }
}