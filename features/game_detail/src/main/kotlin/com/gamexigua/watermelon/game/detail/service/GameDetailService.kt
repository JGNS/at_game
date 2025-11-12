package com.gamexigua.watermelon.detail.service

import android.content.Context
import com.alibaba.android.arouter.facade.annotation.Route
import com.gamexigua.watermelon.core.common.constant.GAME_DETAIL_SERVICE_HOME
import com.gamexigua.watermelon.core.common.service.IGameDetailService
import com.gamexigua.watermelon.detail.GameDetailActivity

@Route(path = GAME_DETAIL_SERVICE_HOME)
class GameDetailService : IGameDetailService {

    override fun toGameDetail(context: Context, gameId: String) {
        GameDetailActivity.start(context, gameId)
    }

    override fun init(context: Context?) {
    }
}