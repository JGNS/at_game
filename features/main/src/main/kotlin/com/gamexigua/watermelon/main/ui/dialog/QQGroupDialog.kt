package com.gamexigua.watermelon.main.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import coil.load
import com.hjq.toast.Toaster
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.model.config.QQGroupConfig
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * QQ群
 */
@SuppressLint("ViewConstructor")
class QQGroupDialog(
    context: Context,
    private val qqGroupConfig: QQGroupConfig
) : CenterPopupView(context) {

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_qq_group
    }

    override fun onCreate() {
        findViewById<View>(R.id.btn_add_qq_group).setOnClickListener {
            val joinQQGroup = joinQQGroup(qqGroupConfig.qqGroupKey)
            if (!joinQQGroup) {
                Toaster.showShort(ResR.string.add_qq_group_failed)
            }
        }

        findViewById<View>(R.id.iv_close_dialog).setOnClickListener {
            dismiss()
        }

        findViewById<TextView>(R.id.tv_qq_group_number).apply {
            text = context.getString(ResR.string.qq_group_number, qqGroupConfig.qqGroupNumber)
        }

        findViewById<ImageView>(R.id.iv_qr_code).apply {
            load(qqGroupConfig.qqGroupQRCode)
        }
    }

    override fun getPopupWidth(): Int {
        return SizeUtils.dp2Px(context, 275)
    }

    // 根据QQ群的key, 加入QQ群
    private fun joinQQGroup(key: String): Boolean {
        val intent = Intent()

        intent.data =
            Uri.parse("mqqopensdkapi://bizAgent/qm/qr?url=http%3A%2F%2Fqm.qq.com%2Fcgi-bin%2Fqm%2Fqr%3Ffrom%3Dapp%26p%3Dandroid%26jump_from%3Dwebapi%26k%3D$key")
        try {
            context.startActivity(intent)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    companion object {
        fun show(context: Context, qqGroupConfig: QQGroupConfig): QQGroupDialog {
            return XPopup
                .Builder(context)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(QQGroupDialog(context, qqGroupConfig))
                .show() as QQGroupDialog
        }
    }
}