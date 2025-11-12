package com.gamexigua.watermelon.control.ui.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.TimeUtils
import com.gamexigua.watermelon.control.databinding.DialogOffMachineSettlementBinding
import com.gamexigua.watermelon.control.viewmodel.OperationSettingsViewModel
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingDialogFragment
import com.orhanobut.logger.Logger
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.hjq.toast.Toaster
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@AndroidEntryPoint
class OffMachineSettlementFragment :
    BaseBindingDialogFragment<DialogOffMachineSettlementBinding>() {

    private val defaultFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private var dialogListener: DialogListener? = null
    private val viewModel by viewModels<OperationSettingsViewModel>()

    override fun initView(view: View, savedInstanceState: Bundle?) {
        dialog?.setCanceledOnTouchOutside(false)

        binding.cancel.setOnClickListener {
            dismiss()
        }

        binding.confirm.setOnClickListener {
            dismiss()
            dialogListener?.getOff()
        }

        defaultFormat.timeZone = TimeZone.getTimeZone("UTC")

        /**
         * 1. 判断用户玩的时间是否处于免费时间段：
         * 00：00 - 16：00
         *
         * 2. 计算当前用户游玩的时间，如果在上面的时间段之内的，则免费，不在以上时间段之内的则收费，一秒钟 0.000833f
         *
         */
        lifecycleScope.launch {
            // 判断是否是免费渠道包
            if (Channel.getDefault().isFreeTimeChannel) {
//                viewModel.getUserChargebackTime().collectLatest { jsonObject ->
//                    Logger.i("jsonObject: $jsonObject")
//                    val chargebackTime = jsonObject.getLong("chargebackTime")
//                    val useTimeValue = jsonObject.getLong("useTimeValue")
//
//                    if (chargebackTime == 0L) {
//                        binding.currentControlOnlineTime.text = "¥0.00"
//                    } else {
//                        val timeValueRMB = chargebackTime * 0.000833f
//                        val timeValueStr = String.format("%.4f", timeValueRMB)
//                        binding.currentControlOnlineTime.text = "¥${timeValueStr}"
//                    }
//
//                    binding.tvTitle.text =
//                        "游戏时长：${TimeUtils.millis2String(useTimeValue * 1000L, defaultFormat)}"
//                }
            } else {
                Logger.i("OffMachineSettlementFragment getUserDetail")

                kotlin.runCatching {

                    viewModel.getUserInfo(TokenManager.getToken()!!, onError = { msg ->
                        Toaster.show(msg)
                    }).collect { info ->
                        Logger.i("gameDetail: 下机：getUserInfo: $info")

                        // 3快钱一小时，0.000833f 是一秒钟消耗的价格
//                        val timeValueRMB = usedDetailData.timeValue.toFloat() * 0.000833f
//                        val timeValueStr = String.format("%.4f", timeValueRMB)
//                        binding.currentControlOnlineTime.text = "¥${timeValueStr}"
                        binding.leftDur.text = "游戏剩余时长：${
                            minutesToHMCompact(info.duration)
                        }"
                        binding.leftDayCard.text = "游戏天卡：${
                            formatExpire(info.expires)
                        }"
                    }
                }
            }
        }
    }
    fun minutesToHMCompact(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 -> "${hours}小时${mins}分钟"
            else -> "${mins}分钟"
        }
    }

    fun formatExpire(expireMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = expireMillis - now
        if (diff <= 0) return "已过期"

        val days = diff / (1000 * 60 * 60 * 24)
        val hours = (diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)

        return when {
            days >= 1 -> "还剩${days}天"
            hours >= 1 -> "还剩${hours}小时"
            else -> "不足1小时"
        }
    }


    fun setListener(dialogListener: DialogListener) {
        this.dialogListener = dialogListener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dialogListener = null
    }

    companion object {
        val TAG: String = OffMachineSettlementFragment::class.java.simpleName

        fun newInstance(): OffMachineSettlementFragment {
            return OffMachineSettlementFragment()
        }
    }


    interface DialogListener {
        fun getOff()
    }
}