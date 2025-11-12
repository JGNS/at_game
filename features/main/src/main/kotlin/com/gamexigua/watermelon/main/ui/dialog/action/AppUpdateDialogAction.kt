package com.gamexigua.watermelon.main.ui.dialog.action

import android.content.Context
import com.gamexigua.watermelon.core.base.utils.action.AbsQueueAction
import com.gamexigua.watermelon.core.model.config.UpdateInfo
import com.gamexigua.watermelon.core.model.game.AppUpgrade
import com.gamexigua.watermelon.main.ui.dialog.AppUpdateDialog

class AppUpdateDialogAction(
    private val context: Context,
    private val updateInfo: AppUpgrade
) : AbsQueueAction() {

    init {
        setIsSyncAction(false)
    }

    override fun handle() {
        AppUpdateDialog.show(context, updateInfo, onDismiss = {
            doNext()
        })
    }
}