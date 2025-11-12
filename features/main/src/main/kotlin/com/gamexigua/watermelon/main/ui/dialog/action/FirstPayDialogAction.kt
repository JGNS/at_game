package com.gamexigua.watermelon.main.ui.dialog.action

import android.content.Context
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.gamexigua.watermelon.core.base.ui.dialog.AdvertCommonDialog
import com.gamexigua.watermelon.core.base.utils.action.AbsQueueAction
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

/**
 * 首充弹窗 dialog action
 */
class FirstPayDialogAction(
    private val context: Context,
    private val updateInfo: PayEntranceAppBean
) : AbsQueueAction() {

    init {
        setIsSyncAction(false)
    }

    override fun handle() {
        AdvertCommonDialog.show(context, updateInfo, object : SimpleCallback() {
            override fun onDismiss(popupView: BasePopupView?) {
                doNext()
            }
        })
    }
}