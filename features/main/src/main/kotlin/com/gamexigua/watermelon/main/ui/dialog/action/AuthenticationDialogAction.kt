package com.gamexigua.watermelon.main.ui.dialog.action

import android.content.Context
import com.gamexigua.watermelon.core.base.utils.action.AbsQueueAction
import com.gamexigua.watermelon.main.ui.dialog.AppUpdateDialog
import com.gamexigua.watermelon.main.ui.dialog.AuthenticationDialog

class AuthenticationDialogAction(
    private val context: Context
) : AbsQueueAction() {

    init {
        setIsSyncAction(false)
    }

    override fun handle() {
        AuthenticationDialog.show(context, onDismiss = {
            doNext()
        })
    }
}