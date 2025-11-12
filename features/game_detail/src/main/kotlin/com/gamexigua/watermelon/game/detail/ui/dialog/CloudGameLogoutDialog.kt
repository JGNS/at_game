package com.gamexigua.watermelon.detail.ui.dialog

import android.content.Context
import androidx.core.content.ContextCompat
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.detail.R
import com.gamexigua.watermelon.detail.databinding.DialogCloudGameGetOffBinding
import com.gamexigua.watermelon.core.res.R as ResR

class CloudGameLogoutDialog(context: Context) : CenterPopupView(context) {

    private lateinit var binding: DialogCloudGameGetOffBinding
    private var listener: Listener? = null

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_cloud_game_get_off
    }

    override fun onCreate() {
        binding = DialogCloudGameGetOffBinding.bind(popupImplView)

        binding.btnReconnectCloudGame.setOnClickListener {
            dismissWith {
                listener?.logout()
                listener = null
            }
        }

        binding.btnDisconnectCloudGame.setOnClickListener {
            dismiss()
        }
    }

    companion object {
        fun show(context: Context): CloudGameLogoutDialog {
            return XPopup
                .Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .navigationBarColor(ContextCompat.getColor(context, ResR.color.white))
                .isLightNavigationBar(true)
                .dismissOnBackPressed(false)
                .isDestroyOnDismiss(true)
                .asCustom(CloudGameLogoutDialog(context))
                .show() as CloudGameLogoutDialog
        }
    }

    fun setListener(listener: Listener) {
        this.listener = listener
    }

    interface Listener {
        fun logout()
    }
}