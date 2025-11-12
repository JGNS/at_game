package com.gamexigua.watermelon.core.base.ui.dialog

import android.content.Context
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import coil.load
import com.blankj.utilcode.util.ClickUtils
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.enums.PopupAnimation
import com.lxj.xpopup.impl.FullScreenPopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.gamexigua.watermelon.core.common.constant.PayEntranceType
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 通用的三方套餐弹窗
 */
class AdvertCommonDialog(context: Context, private val payEntranceAppBean: PayEntranceAppBean) : FullScreenPopupView(context) {

    override fun getImplLayoutId(): Int {
        return ResR.layout.dialog_advert_common
    }

    override fun onCreate() {
        findViewById<ImageView>(ResR.id.image_close).setOnClickListener {
            dismiss()
        }

        val advertCommonImageView = findViewById<ImageView>(ResR.id.dialog_advert_common_iv)
        advertCommonImageView.load(payEntranceAppBean.url)

        val dialogAdvertCommonClickTv = findViewById<View>(ResR.id.dialog_advert_common_click_tv)
        ClickUtils.applyGlobalDebouncing(dialogAdvertCommonClickTv, 500) {

            when (payEntranceAppBean.payKind) {
                PayEntranceType.WEB -> {
                    dismissWith {
                        toWebPage(payEntranceAppBean)
                    }
                }

                PayEntranceType.PRODUCT, PayEntranceType.ITEM_CARD -> {
                    dismissWith {
                        MainServiceProvider.showPayWebBottomDialog(context, payEntranceAppBean, dismiss = {}, buySuccess = {

                        }, infoCallback = { info ->

                        })
                    }
                }
            }
        }
    }

    companion object {
        fun show(context: Context, payEntranceAppBean: PayEntranceAppBean, callback: SimpleCallback? = null) {
            XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .hasShadowBg(true)
                .isDestroyOnDismiss(true)
                .navigationBarColor(ContextCompat.getColor(context, ResR.color.white))
                .isLightNavigationBar(true)
                .setPopupCallback(callback)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(AdvertCommonDialog(context, payEntranceAppBean))
                .apply {
                    show()
                } as AdvertCommonDialog
        }
    }
}