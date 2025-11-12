package com.gamexigua.watermelon.detail.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.detail.R
import com.gamexigua.watermelon.detail.databinding.DialogCloudGameReconnectBinding
import com.orhanobut.logger.Logger

@SuppressLint("ViewConstructor")
class CloudGameReconnectDialog(context: Context, var gameName: String) : CenterPopupView(context) {

    private lateinit var binding: DialogCloudGameReconnectBinding
    private var listener: Listener? = null

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_cloud_game_reconnect
    }

    override fun onCreate() {
        binding = DialogCloudGameReconnectBinding.bind(popupImplView)
        binding.ivDialogMessage.text = "检测到你有其他游戏正在进行，是否切换到${gameName}?"

        binding.btnBackReconnect.setOnClickListener {
            dismissWith {
                listener?.reconnect()
                listener = null
            }
        }

        binding.btnSwitch.setOnClickListener {
            dismissWith {
                listener?.switch()
                listener = null
            }
        }

        binding.ivDialogClose.setOnClickListener {
            dismiss()
        }
    }

    fun setListener(listener: Listener) {
        this.listener = listener
    }

    companion object {
        fun show(context: Context, gameName: String): CloudGameReconnectDialog {
            return XPopup.Builder(context)
                    .popupAnimation(PopupAnimation.NoAnimation)
                    .dismissOnTouchOutside(false)
                    .dismissOnBackPressed(false)
                    .asCustom(CloudGameReconnectDialog(context, gameName))
                    .show() as CloudGameReconnectDialog
        }
    }

    override fun onDismiss() {
        Logger.i("onDismiss")
    }


    interface Listener {
        fun reconnect()

        fun switch()
    }
}