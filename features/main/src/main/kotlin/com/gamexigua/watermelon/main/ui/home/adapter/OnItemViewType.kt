package com.gamexigua.watermelon.main.ui.home.adapter

import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.data.home.HomeEntity

/**
 * 云游戏首页 itemType 分配
 */
class OnItemViewType : BaseMultiItemAdapter.OnItemViewTypeListener<HomeEntity> {
    override fun onItemViewType(position: Int, list: List<HomeEntity>): Int {
        if (position >= 0) {

            val homeEntity = list[position]

            if (homeEntity.isSection) {
                return HomeEntity.ITEM_TITLE
            }

            val moduleType = homeEntity.moduleType ?: HomeEntity.ITEM_UNKNOW
            if (HomeEntity.containType(moduleType)) {
                return moduleType
            }
        }

        return HomeEntity.ITEM_UNKNOW
    }
}
