package com.gamexigua.watermelon.core.base.iml

import com.bytedance.sdk.openadsdk.TTAdDislike

abstract class TTAdDislikeListener : TTAdDislike.DislikeInteractionCallback {
    override fun onShow() {

    }

    override fun onCancel() {
    }
}