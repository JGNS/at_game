package com.gamexigua.watermelon.core.base.utils

import android.app.Activity
import android.content.Context
import android.text.TextUtils
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.impl.LoadingPopupView
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.core.base.ui.loading.CenterLoadingView

/**
 * 等待提示框
 */
class LoadingUtils(private val mContext: Context) {
    private var loadingPopup: LoadingPopupView? = null

    /**
     * 统一耗时操作Dialog
     */
    fun showLoading(txt: String?) {
        if (loadingPopup == null) {
            loadingPopup = XPopup.Builder(mContext).asLoading(txt)
        }

        if (loadingPopup?.isShow == true) {
            loadingPopup?.dismiss()
        }

        if (!TextUtils.isEmpty(txt)) {
            loadingPopup?.setTitle(txt)
        }

        if (mContext is Activity && mContext.isFinishing) {
            return
        }

        loadingPopup?.show()
    }

    /**
     * 关闭Dialog
     */
    fun dismissLoading() {
        if (mContext is Activity && mContext.isFinishing) {
            return
        }

        loadingPopup?.let {
            if (it.isShow) {
                it.dismiss()
            }
        }
    }
}
