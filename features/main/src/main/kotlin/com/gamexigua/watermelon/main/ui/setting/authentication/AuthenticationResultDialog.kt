package com.gamexigua.watermelon.main.ui.setting.authentication

import android.content.Context
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.DialogAuthenticationResultBinding

/**
 * 实名认证结果弹窗
 */
class AuthenticationResultDialog(context: Context) : CenterPopupView(context) {

    private lateinit var binding: DialogAuthenticationResultBinding

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_authentication_result
    }

    override fun onCreate() {
        binding = DialogAuthenticationResultBinding.bind(popupImplView)

        binding.dialogAuthenticationResultIv.setImageResource(R.mipmap.img_authentication_success)
        binding.dialogAuthenticationResultTv.text = "身份信息已通过实名认证"

        binding.dialogAuthenticationResultCd.setOnClickListener {
            dismiss()
        }
    }

    companion object {
        fun show(context: Context, onDismiss: () -> Unit) {
            XPopup
                .Builder(context)
                .dismissOnBackPressed(false)
                .dismissOnTouchOutside(false)
                .setPopupCallback(object : SimpleCallback() {
                    override fun onDismiss(popupView: BasePopupView?) {
                        // 刷新用户信息
                        onDismiss()
                    }
                })
                .asCustom(AuthenticationResultDialog(context))
                .show()
        }
    }
}