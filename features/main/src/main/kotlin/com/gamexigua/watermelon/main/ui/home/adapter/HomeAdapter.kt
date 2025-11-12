package com.gamexigua.watermelon.main.ui.home.adapter

import androidx.lifecycle.Lifecycle
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.data.home.HomeEntity

/**
 * 云游戏首页adapter
 */
class HomeAdapter(lifecycle: Lifecycle) : BaseMultiItemAdapter<HomeEntity>() {

    init {
        addItemType(HomeEntity.ITEM_TITLE, ItemTitle())
            .addItemType(HomeEntity.ITEM_UNKNOW, ItemUnknown())
            .addItemType(HomeEntity.ITEM_TYPE4, Item4())
            .addItemType(HomeEntity.ITEM_TYPE8, Item8(lifecycle))
            .addItemType(HomeEntity.ITEM_TYPE9, Item9())
            .addItemType(HomeEntity.ITEM_TYPE10, Item10())
            .addItemType(HomeEntity.ITEM_TYPE11, Item11())
            .addItemType(HomeEntity.ITEM_TYPE4_AD, Item4AD())
            .onItemViewType(OnItemViewType())
    }
}

