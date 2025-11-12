package com.gamexigua.watermelon.control.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.widget.TextView
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.control.R

@SuppressLint("ViewConstructor")
class ReconnectTipsHorizontalDialog(
    context: Context,
    private val errorTips: String,
    private val dialogListener: DialogListener,
    private val showRestart: Boolean = false
) :
    CenterPopupView(context) {

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_reconnect_tips_horizontal
    }

    override fun onCreate() {
        super.onCreate()
        val tvTips = findViewById<TextView>(R.id.tv_tips)
        tvTips.text = errorTips

        findViewById<View>(R.id.btn_cancel).setOnClickListener {
            dismissWith {
                dialogListener.cancel()
            }
        }

        findViewById<View>(R.id.btn_reconnect).setOnClickListener {
            dismissWith {
                dialogListener.reconnect()
            }
        }

        findViewById<View>(R.id.btn_restart_game).setOnClickListener {
            dismissWith {
                dialogListener.restartGame()
            }
        }

        if (showRestart) {
            findViewById<View>(R.id.btn_restart_game).visibility = View.VISIBLE
        }
    }

    companion object {
        fun show(context: Context, errorTips: String, dialogListener: DialogListener): BasePopupView {
            val horizontalDialog = ReconnectTipsHorizontalDialog(context, errorTips, dialogListener)
            return XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .isViewMode(true)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(horizontalDialog)
                .show()
        }

        fun show(context: Context, errorTips: String, showRestart: Boolean, dialogListener: DialogListener): BasePopupView {
            val horizontalDialog = ReconnectTipsHorizontalDialog(context, errorTips, dialogListener, showRestart)
            return XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .isViewMode(true)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(horizontalDialog)
                .show()
        }
    }

    interface DialogListener {
        fun cancel()

        fun reconnect()

        fun restartGame()
    }
}