package com.gamexigua.watermelon.core.base.iml

import android.view.View
import com.bytedance.sdk.openadsdk.TTNativeExpressAd

abstract class TTNativeExpressListener : TTNativeExpressAd.ExpressAdInteractionListener {
    override fun onAdClicked(view: View, type: Int) {
    }

    override fun onAdShow(view: View, type: Int) {
    }

    override fun onRenderFail(view: View, message: String, code: Int) {
    }
}