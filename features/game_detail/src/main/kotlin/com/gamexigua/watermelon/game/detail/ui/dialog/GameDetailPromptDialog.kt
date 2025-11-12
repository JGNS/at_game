package com.gamexigua.watermelon.detail.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.detail.R
import com.gamexigua.watermelon.detail.databinding.DialogGamePromptBinding

@SuppressLint("ViewConstructor")
class GameDetailPromptDialog(
    context: Context,
    private val bounceTitle: String,
    private val bounceText: String,
    private val startConnectGame: (isCheck: Boolean) -> Unit,
) : CenterPopupView(context) {

    private lateinit var binding: DialogGamePromptBinding

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_game_prompt
    }

    override fun onCreate() {
        binding = DialogGamePromptBinding.bind(popupImplView)
        binding.tvTitle.text = bounceTitle
        binding.tvBounce.text = bounceText

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnSure.setOnClickListener {
            val checked = binding.checkBox.isChecked
            dismissWith {
                startConnectGame(checked)
            }
        }
    }

    companion object {
        fun show(context: Context, bounceTitle: String, bounceText: String, startConnectGame: (isCheck: Boolean) -> Unit): GameDetailPromptDialog {
            return XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .hasNavigationBar(true)
                .isLightNavigationBar(false)
                .asCustom(GameDetailPromptDialog(context, bounceTitle, bounceText, startConnectGame))
                .show() as GameDetailPromptDialog
        }
    }
}