package com.gamexigua.watermelon.main.ui.dialog

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commit
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BottomPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.core.common.constant.AD_ID
import com.gamexigua.watermelon.core.common.constant.CHANNEL_ID
import com.gamexigua.watermelon.core.common.constant.EXTRA_DIALOG_HEIGHT
import com.gamexigua.watermelon.core.common.constant.EXTRA_URL
import com.gamexigua.watermelon.core.common.constant.HEAD
import com.gamexigua.watermelon.core.common.constant.PAY_ENTRANCE_APP_DATA
import com.gamexigua.watermelon.core.common.constant.POSITION
import com.gamexigua.watermelon.core.common.constant.PRODUCT_ID
import com.gamexigua.watermelon.core.common.constant.PayWebDialogListener
import com.gamexigua.watermelon.core.common.constant.TITLE
import com.gamexigua.watermelon.core.common.constant.USER_ID
import com.gamexigua.watermelon.core.common.constant.USER_TYPE
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.main.ui.web.WebFragment
import com.gamexigua.watermelon.channel.Channel
import me.jessyan.autosize.utils.AutoSizeUtils
import com.gamexigua.watermelon.core.res.R as ResR

class PayWebBottomDialog(
    context: Context,
    private val bundle: Bundle,
    private val payWebBottomDialogListener: PayWebDialogListener? = null,
) : BottomPopupView(context) {

    private lateinit var webFragment: WebFragment

    override fun getImplLayoutId(): Int {
        return ResR.layout.dialog_pay_web_bottom
    }

    override fun onCreate() {
        val finalWebUrl = bundle.getString(EXTRA_URL) ?: ""
        webFragment = WebFragment.newInstance(finalWebUrl, 1)
        webFragment.setDialogListener(object : WebFragment.DialogListener {
            override fun back() {
                payWebBottomDialogListener?.closeDialog()
                dismiss()
            }

            override fun buySuccess() {
                /**
                 * 支付成功, 关闭当前弹窗
                 */
                payWebBottomDialogListener?.buySuccess()
                dismiss()
            }

            override fun info(info: String) {
                payWebBottomDialogListener?.info(info)
                dismiss()
            }
        })

        (context as FragmentActivity).supportFragmentManager.commit {
            replace(ResR.id.fragment_container, webFragment)
            setReorderingAllowed(true)
            addToBackStack(WebFragment::class.simpleName)
        }
    }

    override fun getMaxHeight(): Int {
        val dialogHeight = bundle.getFloat(EXTRA_DIALOG_HEIGHT)
        return if (dialogHeight == 0f) {
            super.getPopupHeight()
        } else {
            AutoSizeUtils.dp2px(context, dialogHeight)
        }
    }

    /**
     * dismiss 后,销毁Fragment
     */
    override fun onDismiss() {
        (context as FragmentActivity)
            .supportFragmentManager
            .beginTransaction()
            .remove(webFragment)
            .commitAllowingStateLoss()
    }

    companion object {
        fun showPayDialog(
            context: Context,
            webUrl: String,
            dialogHeight: Float = 398f,
            payWebBottomDialogListener: PayWebDialogListener? = null,
        ): PayWebBottomDialog {

            val bundle = Bundle()
            bundle.putString(EXTRA_URL, webUrl)
            bundle.putFloat(EXTRA_DIALOG_HEIGHT, dialogHeight)

            return XPopup.Builder(context)
                .dismissOnTouchOutside(true)
                .enableDrag(true)
                .dismissOnBackPressed(true)
                .isViewMode(true)
                .popupAnimation(PopupAnimation.TranslateFromBottom)
                .asCustom(PayWebBottomDialog(context, bundle, payWebBottomDialogListener))
                .show() as PayWebBottomDialog
        }

        /**
         * 显示支付弹窗，套餐
         *
         * head 代表顶部的head
         *    1有 0无
         */
        fun showPayDialog(
            context: Context,
            payEntranceAppBean: PayEntranceAppBean,
            payWebBottomDialogListener: PayWebDialogListener? = null,
            head: Int = 0,
        ): PayWebBottomDialog {
            val userInfoData = UserManager.getUserInfo()!!
            val userId = userInfoData.userId
            val userType = ""
//            val userType = userInfoData.userType

            val channel = Channel.getDefault().channel

            val urlStringBuilder = StringBuilder()
            urlStringBuilder
                .append(payEntranceAppBean.payUrl).append("&")
                .append(USER_ID).append("=").append(userId).append("&")
                // .append(TOKEN).append("=").append(token).append("&")
                .append(USER_TYPE).append("=").append(userType).append("&")
                .append(PRODUCT_ID).append("=").append(payEntranceAppBean.activeId).append("&")
                .append(HEAD).append("=").append(head).append("&")
                .append(TITLE).append("=").append(payEntranceAppBean.payName).append("&")
                .append(CHANNEL_ID).append("=").append(channel).append("&")
                .append(POSITION).append("=").append(payEntranceAppBean.position).append("&")
                .append(AD_ID).append("=").append(payEntranceAppBean.id)

            val bundle = Bundle()
            bundle.putString(EXTRA_URL, urlStringBuilder.toString())
            bundle.putFloat(EXTRA_DIALOG_HEIGHT, 540f)
            bundle.putParcelable(PAY_ENTRANCE_APP_DATA, payEntranceAppBean)

            return XPopup.Builder(context)
                .dismissOnTouchOutside(false)
                .enableDrag(false)
                .isViewMode(true)
                .dismissOnBackPressed(false)
                .hasNavigationBar(false)
                .popupAnimation(PopupAnimation.TranslateFromBottom)
                .asCustom(PayWebBottomDialog(context, bundle, payWebBottomDialogListener))
                .show() as PayWebBottomDialog
        }
    }
}