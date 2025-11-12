package com.gamexigua.watermelon.main.ui.dialog

import android.content.Context
import android.text.style.ClickableSpan
import android.view.View
import androidx.core.content.ContextCompat
import com.blankj.utilcode.util.SpanUtils
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.main.BuildConfig
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.DialogPrivacyAuthorizationBinding
import com.gamexigua.watermelon.core.res.R as ResR

class PrivacyAuthorizationDialog(
    context: Context,
    private val exitApp: () -> Unit,
    private val agreePrivacyAuthorization: () -> Unit
) : CenterPopupView(context) {

    lateinit var binding: DialogPrivacyAuthorizationBinding

    companion object {

        const val SHOW_NEW_SESSION_DIALOG = "NewSessionDialog"

        fun show(context: Context, exitApp: () -> Unit, agreePrivacyAuthorization: () -> Unit) {
            XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(PrivacyAuthorizationDialog(context, exitApp, agreePrivacyAuthorization))
                .show()
        }
    }

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_privacy_authorization
    }

    override fun onCreate() {
        binding = DialogPrivacyAuthorizationBinding.bind(popupImplView)
        setDefaultViewInfo()

        binding.btnSure.setOnClickListener {
            dismissWith(agreePrivacyAuthorization)
        }
    }

    private fun setDefaultViewInfo() {

        binding.tvTitle.text =
            context.getString(ResR.string.privacy_authorization_title, AppConstant.AppName)
        binding.btnCancel.text = "暂不使用"
        binding.btnSure.text = "同意"

        SpanUtils.with(binding.tvMessage)
            .append("为保障您的使用权益，在您使用前请充分阅读并了解")
            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_64))
            .append("《用户协议》")
            .setClickSpan(ContextCompat.getColor(context, ResR.color.color_f7b500), false) {
                toWebPage(
                    AppConstant.WebUrl.USER_AGREEMENT,
                    showToolbar = true,
                    title = "用户协议"
                )
            }
            .append("和")
            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_64))
            .append("《隐私政策》")
            .setClickSpan(ContextCompat.getColor(context, ResR.color.color_f7b500), false) {
                toWebPage(
                    AppConstant.WebUrl.PRIVACY_AGREEMENT,
                    showToolbar = true,
                    title = "隐私政策"
                )
            }
            .appendLine("的全部内容；")
            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_64))

            .appendLine()

            .append("如果您未满14周岁，您还需要通知您的监护人共同阅读")
            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_64))
            .append("《儿童隐私保护指引》")
            .setClickSpan(ContextCompat.getColor(context, ResR.color.color_f7b500), false) {
                // 跳转儿童隐私保护指引页面
                toWebPage(
                    AppConstant.WebUrl.PRIVACY_AGREEMENT,
                    showToolbar = true,
                    title = "隐私政策"
                )
            }
            .appendLine("；")
            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_64))

            .appendLine()

            .append("点击“同意”即表示您或您的监护人已阅读并同意全部条款。")
            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_64))
            .create()

        binding.btnCancel.setOnClickListener {
            dismissWith(exitApp)
        }
    }
}
