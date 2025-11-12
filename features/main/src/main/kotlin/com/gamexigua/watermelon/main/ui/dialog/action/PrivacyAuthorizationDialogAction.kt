package com.gamexigua.watermelon.main.ui.dialog.action

import android.content.Context
import android.os.Process
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.base.utils.TTAdSdkUtils
import com.gamexigua.watermelon.core.base.utils.action.AbsQueueAction
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.main.ui.dialog.PrivacyAuthorizationDialog
import com.tencent.mmkv.MMKV
import kotlin.system.exitProcess

class PrivacyAuthorizationDialogAction(
    private val context: Context
) : AbsQueueAction() {

    init {
        setIsSyncAction(false)
    }

    override fun handle() {
        PrivacyAuthorizationDialog.show(context, {
            Process.killProcess(Process.myPid())
            exitProcess(0)
        }, {
            // 同意
            MMKV.defaultMMKV().encode(MMKVTag.KEY_PRIVACY_STATUS, true)
            Channel.getDefault().start()
            TTAdSdkUtils.start(context)
            HmcpSdk.initSdk(context)
            AnTongSdk.initSdk(context)
            Channel.getDefault().initOAID(context.applicationContext)
            doNext()
        })
    }
}