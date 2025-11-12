package com.gamexigua.watermelon.main.service

import android.content.Context
import androidx.core.content.ContextCompat
import com.alibaba.android.arouter.facade.annotation.Route
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.gamexigua.watermelon.core.common.constant.DIALOG_SERVICE
import com.gamexigua.watermelon.core.common.service.IDialogService
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.ui.dialog.QueueDialog


@Route(path = DIALOG_SERVICE)
class DialogService : IDialogService {

    private var queueDialog: QueueDialog? = null

    override fun showQueueDialog(context: Context, dispatchQueueInfo: DispatchQueueInfo?) {
        val navigationBarColor = ContextCompat.getColor(context, R.color.white)
        queueDialog = XPopup.Builder(context)
            .navigationBarColor(navigationBarColor)
            .isLightNavigationBar(true)
            .enableDrag(false)
            .keepScreenOn(true)
            .isViewMode(true)
            .setPopupCallback(object : SimpleCallback() {
                override fun onDismiss(popupView: BasePopupView?) {
                    queueDialog = null
                }
            })
            .dismissOnTouchOutside(false)
            .asCustom(QueueDialog(context, dispatchQueueInfo))
            .show() as? QueueDialog
    }

    override fun updateQueueData(dispatchQueueInfo: DispatchQueueInfo?) {
        queueDialog?.updateQueueData(dispatchQueueInfo)
    }

    override fun dismissQueueDialog() {
        queueDialog?.dismiss()
        queueDialog = null
    }

    override fun init(context: Context?) {

    }
}