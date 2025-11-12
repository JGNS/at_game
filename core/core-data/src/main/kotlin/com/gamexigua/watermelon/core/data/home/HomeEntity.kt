package com.gamexigua.watermelon.core.data.home

import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.gamexigua.watermelon.core.model.SpareadModule
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

class HomeEntity(
    val sectionTitle: SpareadModule? = null,
    val spareadRecord: SpareadRecords? = null,

    /**
     * 一些特殊的布局，需要整个游戏的list
     */
    val spareadRecords: List<SpareadRecords>? = null,
    // 广告位
    val payEntranceAppBean: List<PayEntranceAppBean>? = null,
    val ttNativeExpressAd: TTNativeExpressAd? = null,
    val moduleType: Int? = null
) {
    val isSection: Boolean
        get() = sectionTitle != null

    companion object {
        // 标题
        const val ITEM_TITLE = -999999

        // 更多推荐 游戏万花筒
        const val ITEM_TYPE4 = 4

        // 首页顶部banner
        const val ITEM_TYPE8 = 8

        // 小布力荐，大家都在玩
        const val ITEM_TYPE9 = 9

        // 新游速递，追踪好游戏
        const val ITEM_TYPE10 = 10

        // 排行榜 Top10
        const val ITEM_TYPE11 = 11
        const val ITEM_UNKNOW = 13

        // 在 "更多推荐 游戏万花筒" 里面的广告
        const val ITEM_TYPE4_AD = 14

        fun containType(type: Int): Boolean {
            // 判断 type 是否是上面的集中类型
            return type == ITEM_TYPE4 ||
                    type == ITEM_TYPE8 ||
                    type == ITEM_TYPE9 ||
                    type == ITEM_TYPE10 ||
                    type == ITEM_TYPE11 ||
                    type == ITEM_TYPE4_AD
        }
    }
}