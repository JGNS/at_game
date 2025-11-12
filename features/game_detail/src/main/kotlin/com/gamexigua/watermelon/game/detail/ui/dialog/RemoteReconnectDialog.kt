package com.gamexigua.watermelon.detail.ui.dialog

import android.content.Context
import android.view.View
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.gamexigua.watermelon.detail.R

class RemoteReconnectDialog(context: Context, val dialogListener: DialogListener) : CenterPopupView(context) {

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_remote_reconnect
    }

    override fun onCreate() {
        findViewById<View>(R.id.btn_reconnect).setOnClickListener {
            dialogListener.reconnect()
            dismiss()
        }

        findViewById<View>(R.id.btn_cancel_connect).setOnClickListener {
            dismiss()
        }

    }

    companion object {
        fun show(context: Context, dialogListener: DialogListener) {
            XPopup.Builder(context)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(RemoteReconnectDialog(context, dialogListener))
                .show()
        }
    }

    interface DialogListener {
        fun reconnect()
    }
}