package com.gamexigua.watermelon.core.base.iml

import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTRewardVideoAd

open class RewardVideoAdListener : TTAdNative.RewardVideoAdListener {
    override fun onError(code: Int, message: String) {
    }

    override fun onRewardVideoAdLoad(ad: TTRewardVideoAd?) {
    }

    override fun onRewardVideoCached() {
    }

    override fun onRewardVideoCached(ad: TTRewardVideoAd?) {
    }
}