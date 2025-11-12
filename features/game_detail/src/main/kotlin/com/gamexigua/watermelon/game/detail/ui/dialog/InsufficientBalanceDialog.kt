package com.gamexigua.watermelon.game.detail.ui.dialog

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.Window
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.ui.dialog.BaseDialogFragment
import com.gamexigua.watermelon.core.base.ui.dialog.DialogLayoutCallback
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.constant.PayEntranceType
import com.gamexigua.watermelon.core.common.constant.toMemberPrivilegePage
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.detail.R
import com.gamexigua.watermelon.detail.databinding.DialogInsufficientBalanceNormalBinding
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.gamexigua.watermelon.core.res.R as ResR

@AndroidEntryPoint
class InsufficientBalanceDialog : BaseDialogFragment() {

    private lateinit var binding: DialogInsufficientBalanceNormalBinding
    private lateinit var viewModel: InsufficientBalanceViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[InsufficientBalanceViewModel::class.java]
        viewModel.getInsufficientBalance()
    }

    fun init(context: Context): BaseDialogFragment {
        super.init(context, object : DialogLayoutCallback {
            override fun bindTheme(): Int {
                return ResR.style.CommonContentDialogStyle
            }

            override fun bindLayout(): Int {
                return R.layout.dialog_insufficient_balance_normal
            }

            override fun initView(dialog: BaseDialogFragment, contentView: View) {
                dialog.dialog?.setCanceledOnTouchOutside(false)
                binding = DialogInsufficientBalanceNormalBinding.bind(contentView)

                binding.tvDialogTitle.text = "游戏时长不足"

                val ssb = SpannableStringBuilder()
                ssb.append("因你的游戏时长不足1分钟\n无法启动游戏")
                val indexOf = ssb.indexOf("\n")
                ssb.setSpan(
                    ForegroundColorSpan(context.getColor(ResR.color.color_d19626)),
                    indexOf + 1,
                    ssb.length,
                    SpannableStringBuilder.SPAN_INCLUSIVE_INCLUSIVE
                )
                binding.tvDialogMsg.text = ssb

                binding.btnCancel.setOnClickListener {
                    dismiss()
                }

                binding.btnToPay.setOnClickListener {
                    val payEntranceAppBean = viewModel.payEntranceAppBean
                    if (payEntranceAppBean != null) {
                        when (payEntranceAppBean.payKind) {
                            PayEntranceType.WEB -> {
                                toWebPage(payEntranceAppBean)
                            }

                            else -> {
                                toMemberPrivilegePage(Channel.getDefault().isFreeTimeChannel)
                            }
                        }
                    } else {
                        toMemberPrivilegePage(Channel.getDefault().isFreeTimeChannel)
                    }
                    dismiss()
                }

                binding.tvPositiveBtn.text = "立即充值"
                binding.ivDialogImg.setImageResource(R.mipmap.img_dialog_insufficient_balance)
            }

            override fun setWindowStyle(window: Window?) {
                window?.navigationBarColor = ContextCompat.getColor(context, ResR.color.white)
            }

            override fun onCancel(dialog: BaseDialogFragment) {
            }

            override fun onDismiss(dialog: BaseDialogFragment) {
            }
        })
        return this
    }

    override fun onStart() {
        super.onStart()
        val window = dialog?.window
        if (window != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                window?.navigationBarColor = ContextCompat.getColor(requireContext(), ResR.color.white)
            }
        }
    }
}

@HiltViewModel
class InsufficientBalanceViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    var payEntranceAppBean: PayEntranceAppBean? = null

    /**
     * 获取秒进通道广告位状态
     */
    fun getInsufficientBalance() {
        // 如果没有付费过，就跳转首充页面
//        val isPayUser = UserManager.getUserInfo()?.isPayUser() ?: false
//        val positionId = if (isPayUser) {
//            PayEntrancePosition.INSUFFICIENT_BALANCE
//        } else {
//            PayEntrancePosition.FIRST_PAY
//        }

//        viewModelScope.launch {
//            userRepository.getPayEntranceApp(positionId).collect { result ->
//                payEntranceAppBean = result
//            }
//        }
    }
}