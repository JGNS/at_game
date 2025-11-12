package com.gamexigua.watermelon.core.common.service

import android.content.Context
import com.alibaba.android.arouter.facade.template.IProvider

/**
 * @desc   游戏详情页模块相关接口
 */
interface IGameDetailService : IProvider {

    /**
     * 跳转游戏详情页
     */
    fun toGameDetail(context: Context, gameId: String)

}