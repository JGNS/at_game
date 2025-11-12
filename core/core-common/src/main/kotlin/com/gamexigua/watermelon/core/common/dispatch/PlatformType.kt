package com.gamexigua.watermelon.core.common.dispatch

enum class PlatformType(val type: Int) {
    // 未知，默认
    UN_KNOW(0),

    // 布卡云电脑
    BUKA_CLOUD_PC(1),

    // 布卡云游戏
    BUKA_CLOUD_GAME(2),

    // 腾讯云游戏
    TENCENT_CLOUD_GAME(3),

    // 腾讯云手游
    TENCENT_PHONE_GAME(4),

    // 易点玩云游戏
    EASY_PLAYER_CLOUD_GAME(5),

    // 靠谱云游戏
    KAO_PU_PLAYER_CLOUD_GAME(6),

    // 海马云
    HAI_MA_PLAYER_CLOUD_GAME(7),

    // 安通云
    AN_TONG_PLAYER_CLOUD_GAME(8),

    // 调度中心
    DIS_PATCH_CENTER(999)
}
