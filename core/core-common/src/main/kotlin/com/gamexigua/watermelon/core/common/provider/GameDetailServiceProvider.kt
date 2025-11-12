package com.gamexigua.watermelon.core.common.provider

import android.content.Context
import androidx.annotation.Keep
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.GAME_DETAIL_SERVICE_HOME
import com.gamexigua.watermelon.core.common.service.IGameDetailService

@Keep
object GameDetailServiceProvider {

    @Autowired(name = GAME_DETAIL_SERVICE_HOME)
    lateinit var gameDetailService: IGameDetailService

    init {
        ARouter.getInstance().inject(this)
    }

    /**
     * 跳转详情页主页
     * @param context
     */
    fun toGameDetail(context: Context, gameId: String) {
        gameDetailService.toGameDetail(context, gameId)
    }
}