package com.gamexigua.watermelon.core.base.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.blankj.utilcode.util.ToastUtils
import com.gamexigua.watermelon.core.base.event.ConnectFailedEvent
import com.gamexigua.watermelon.core.base.event.ConnectSuccessEvent
import com.gamexigua.watermelon.core.base.event.QueueDialogEvent
import com.gamexigua.watermelon.core.base.event.QueueDialogEventType
import com.gamexigua.watermelon.core.base.event.SupplierEvent
import com.gamexigua.watermelon.core.base.ext.isTopActivity
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_CREATE_SESSION_TIMEOUT_LOGOUT
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_EMPTY_DC_LIST
import com.gamexigua.watermelon.core.base.mobileirdc.manage.REASON_RUN_OUT_OF_TIME
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.base.utils.RequestDeviceSuccess
import com.gamexigua.watermelon.core.base.utils.hasFastPlay
import com.gamexigua.watermelon.core.common.constant.ARouterNavigation
import com.gamexigua.watermelon.core.common.constant.MobileirdcAppCode
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.DialogServiceProvider
import com.gamexigua.watermelon.core.common.provider.IDispatchServiceProvider
import com.gamexigua.watermelon.core.common.provider.IServerRoomServiceProvider
import com.gamexigua.watermelon.core.model.game.Archives
import com.gamexigua.watermelon.core.model.game.SignInfo
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 用来显示dialog的通用
 */
abstract class BaseEventActivity<VB : ViewBinding> : BaseDialogActivity<VB>() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: QueueDialogEvent) {
        if (!isTopActivity()) {
            return
        }
        when (event.eventType) {
            QueueDialogEventType.QUEUE_DIALOG_SHOW -> {
                dismissLoading()
                val dispatchQueueInfo = event.dispatchQueueInfo
                showQueueDialog(dispatchQueueInfo)
            }

            QueueDialogEventType.QUEUE_DIALOG_DATA_UPDATE -> {
                // 更新排队数据
                DialogServiceProvider.updateQueueData(event.dispatchQueueInfo)
            }

            QueueDialogEventType.QUEUE_DIALOG_DISMISS -> {
                DialogServiceProvider.dismissQueueDialog()
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: ConnectSuccessEvent) {
        if (!isTopActivity()) {
            return
        }

        if (event.platformType == PlatformType.KAO_PU_PLAYER_CLOUD_GAME) {
            dismissLoading()
            ARouterNavigation.toKaopuyun(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: ConnectFailedEvent) {
        if (!isTopActivity()) {
            return
        }

        dismissLoading()

        val reason = event.reason

        if (reason == REASON_CREATE_SESSION_TIMEOUT_LOGOUT) {
            // 获取 session 超时,需要重新去调用重连
            refreshCloudGameConnectState()
        } else if (reason == REASON_RUN_OUT_OF_TIME) {
            // 余额不足
            showInsufficientBalanceDialog()
        } else if (reason == REASON_EMPTY_DC_LIST) {
            Toaster.show("没有找到合适的机房")
        } else {
            // 如果排队队列也在,也要去断开
            DialogServiceProvider.dismissQueueDialog()
            Toaster.show("连接异常")
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: SupplierEvent) {
        if (!isTopActivity()) {
            return
        }
        val platformType = event.platformType
        val eventType = event.eventType
        val archives = event.archives

        // 提前获取 hasFastPlay，减少重复代码
        val hasFastPlay = UserManager.getUserInfo()?.hasFastPlay() ?: false

        // 通用的处理设备请求的方法
        fun requestDevice(gameId: Int, packageName: String, archives: Archives?, requestDevice: (Int, String, Boolean, Archives?) -> Unit) {
            if (packageName.isEmpty()) {
                DialogServiceProvider.dismissQueueDialog()
                Toaster.show("游戏ID没有设置")
            } else {
                requestDevice(gameId, packageName, hasFastPlay, archives)
            }
        }

        // 根据平台类型和事件类型处理
        when (platformType) {
            PlatformType.HAI_MA_PLAYER_CLOUD_GAME -> {
                if (eventType == SupplierEvent.REQUEST_HAI_MA_DEVICE) {
                    requestDevice(event.gameId, event.hmcpPackageName, archives, ::requestHmcpDevice)
                }
            }

            PlatformType.AN_TONG_PLAYER_CLOUD_GAME -> {
                requestDevice(event.gameId, event.anTongPackageName, archives, ::requestAnTongDevice)
            }

            else -> {
                // 其他平台暂时不处理
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == MobileirdcAppCode.REQUEST_KPY) {
            when (resultCode) {
                MobileirdcAppCode.RESULT_ON_GET_OFF -> {
                    // 说明是下机结算
                    IServerRoomServiceProvider.logout()
                    // 不用调用获取历史记录了，直接显示秒玩按钮
                    resetConnectButtonStatus()
                    return
                }

                MobileirdcAppCode.RESULT_ABNORMAL_EXIT -> {
                    // 异常退出,直接断开就行了
                    IServerRoomServiceProvider.close()
                }

                MobileirdcAppCode.RESULT_RE_TRY_FAILED -> {
                    // 先断开
                    IServerRoomServiceProvider.close()
                    // 然后再进行重连操作
                    showRemoteReconnectDialog()
                }

                MobileirdcAppCode.RESULT_ON_LEAVE_TEMPORARILY -> {
                    // 暂时离开
                    IServerRoomServiceProvider.close()
                }

                MobileirdcAppCode.TOO_LONG_NOT_CONTROL -> {
                    ToastUtils.showShort("系统检测您长时间没有操作,已自动下机")
                    resetConnectButtonStatus()
                    return
                }
            }

            refreshCloudGameConnectState()
        }
    }

    /**
     * 刷新云游戏重连状态,主要提供给 GameDetailActivity 刷新
     */
    open fun refreshCloudGameConnectState() {
    }

    /**
     * 重置按钮的连接状态，直接显示立即秒玩按钮
     */
    open fun resetConnectButtonStatus() {
    }

    open fun showInsufficientBalanceDialog() {

    }

    open fun showRemoteReconnectDialog() {

    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    private fun requestHmcpDevice(gameId: Int, hmcpPackageName: String, fastPlay: Boolean, archives: Archives?) {
        HmcpSdk.initHmcpVideoView(this)
        val userId = UserManager.getUserInfo()!!.userId
        val userToken = TokenManager.getToken()!!
        HmcpSdk.play(userId!!, userToken, gameId, hmcpPackageName, fastPlay, HmcpSdk.APP_CHANNEL, archives, object : RequestDeviceSuccess {
            override fun onRequestDeviceSuccess() {
                dismissLoading()
                DialogServiceProvider.dismissQueueDialog()
                IDispatchServiceProvider.onRequestDeviceSuccess()
                ARouterNavigation.toHmcp(this@BaseEventActivity)
            }

            override fun onRequestDeviceFailed(errorMessage: String) {
                // 启动海马云游戏失败
                dismissLoading()
                DialogServiceProvider.dismissQueueDialog()
                if (errorMessage.contains("服务器繁忙")) {
                    Toaster.show("机器正在重启中，请稍候尝试")
                } else {
                    Toaster.show(errorMessage)
                }
            }

            override fun onStopPlay() {
                // 重新发起调度链接
                IDispatchServiceProvider.reconnectDispatch()
            }
        })
    }

    private fun requestAnTongDevice(gameId: Int, anTongPackageName: String, fastPlay: Boolean, archives: Archives?) {
//        AnTongSdk.initAnTongVideoView(this)
//        val userId = UserManager.getUserInfo()!!.userId
//        val userToken = TokenManager.getToken()!!
//        AnTongSdk.play(userId, userToken,
//            gameId, anTongPackageName, archives, object : RequestDeviceSuccess {
//                override fun onRequestDeviceSuccess() {
//                    lifecycleScope.launch(Dispatchers.Main) {
//                        dismissLoading()
//                        DialogServiceProvider.dismissQueueDialog()
//                        IDispatchServiceProvider.onRequestDeviceSuccess()
//                        ARouterNavigation.toAnTong(this@BaseEventActivity)
//                    }
//                }
//
//                override fun onRequestDeviceFailed(errorMessage: String) {
//                    lifecycleScope.launch(Dispatchers.Main) {
//                        // 启动游戏失败
//                        dismissLoading()
//                        DialogServiceProvider.dismissQueueDialog()
//                        if (errorMessage.contains("服务器繁忙")) {
//                            Toaster.show("机器正在重启中，请稍候尝试")
//                        } else {
//                            Toaster.show(errorMessage)
//                        }
//                    }
//                }
//
//                override fun onStopPlay() {
//                    // 重新发起调度链接
//                    IDispatchServiceProvider.reconnectDispatch()
//                }
//            })
    }
}