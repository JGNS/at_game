package com.gamexigua.watermelon.core.base.iml

import android.os.Bundle
import com.bytedance.sdk.openadsdk.TTRewardVideoAd

open class RewardAdInteractionListener : TTRewardVideoAd.RewardAdInteractionListener {
    override fun onAdShow() {
    }

    override fun onAdVideoBarClick() {
    }

    override fun onAdClose() {
    }

    override fun onVideoComplete() {
    }

    override fun onVideoError() {
    }

    override fun onRewardVerify(rewardVerify: Boolean, rewardAmount: Int, rewardName: String?, errorCode: Int, errorMsg: String?) {
    }

    override fun onRewardArrived(isRewardValid: Boolean, rewardType: Int, extraInfo: Bundle?) {
    }

    override fun onSkippedVideo() {
    }
}