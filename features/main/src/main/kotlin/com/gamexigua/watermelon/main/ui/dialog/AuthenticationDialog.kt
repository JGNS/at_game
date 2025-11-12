package com.gamexigua.watermelon.main.ui.dialog

import android.content.Context
import com.blankj.utilcode.util.ClickUtils
import com.blankj.utilcode.util.TimeUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.R as mianR
import com.gamexigua.watermelon.main.databinding.DialogAuthenticationBinding
import com.gamexigua.watermelon.main.ui.setting.authentication.AuthenticationActivity
import com.tencent.mmkv.MMKV

/**
 * 首页实名认证提示弹窗
 */
class AuthenticationDialog(context: Context) : CenterPopupView(context) {

    private lateinit var binding: DialogAuthenticationBinding

    override fun getImplLayoutId(): Int {
        return mianR.layout.dialog_authentication
    }

    override fun onCreate() {
        binding = DialogAuthenticationBinding.bind(popupImplView)
        binding.dialogAuthenticationContentTv.text =
            context.getString(R.string.authentication_content_text, AppConstant.AppName)

        val currentDate = TimeUtils.getNowString(TimeUtils.getSafeDateFormat("yyyy-MM-dd"))
        MMKV.defaultMMKV().encode(MMKVTag.HOME_AUTH_DIALOG_SHOW, currentDate)

        ClickUtils.applySingleDebouncing(binding.dialogAuthenticationLeftCd, 500) {
            dismiss()
        }

        ClickUtils.applySingleDebouncing(binding.dialogAuthenticationRightCd, 500) {
            dismissWith {
                AuthenticationActivity.start(context)
            }
        }
    }

    companion object {
        fun show(context: Context, onDismiss: () -> Unit) {
            XPopup
                .Builder(context)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .setPopupCallback(object : SimpleCallback() {
                    override fun onDismiss(popupView: BasePopupView?) {
                        onDismiss()
                    }
                })
                .isDestroyOnDismiss(true)
                .asCustom(AuthenticationDialog(context))
                .show()
        }
    }
}