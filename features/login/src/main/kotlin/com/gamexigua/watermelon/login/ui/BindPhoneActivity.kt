package com.gamexigua.watermelon.login.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ClickUtils
import com.blankj.utilcode.util.RegexUtils
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.login.databinding.ActivityBindPhoneBinding
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Timer
import kotlin.concurrent.timer
import com.gamexigua.watermelon.core.res.R as ResR

@AndroidEntryPoint
class BindPhoneActivity : BaseActivity<ActivityBindPhoneBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()
    private var timer: Timer? = null

    private var countDownTime = 0
    private var MAX_TIME = 60
    private val wxOpenId by lazy {
        intent.getStringExtra(EXTRA_WX_OPENID) ?: ""
    }

    private val wxUnionId by lazy {
        intent.getStringExtra(EXTRA_WX_UNION_ID) ?: ""
    }

    private val qqOpenId by lazy {
        intent.getStringExtra(EXTRA_QQ_OPENID) ?: ""
    }

    private fun getVerificationCode() {
        val phone = binding.etPhone.text?.trim()?.toString() ?: ""
        if (!RegexUtils.isMobileSimple(phone)) {
            Toaster.showShort(ResR.string.error_phone_number)
            return
        }

        showLoading()

        binding.idGetCode.isEnabled = false
        loginViewModel.getVerificationCode(phone)
    }

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.setStatusBarLightMode(this, false)
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolBarLayout)
        binding.idGetCode.setOnClickListener {
            getVerificationCode()
        }

        binding.ivBack.setOnClickListener {
            toLoginActivity()
        }
        onBackPressedDispatcher.addCallback {
            toLoginActivity()
        }

        binding.etPhone.addTextChangedListener { editable: Editable? ->
            val length = editable?.length ?: 0
            binding.btnBind.isEnabled = length == 11
        }

        ClickUtils.applySingleDebouncing(binding.btnBind) {
            val phone = binding.etPhone.text.toString()

            // 判断是否是手机号码
            if (!RegexUtils.isMobileSimple(phone)) {
                Toaster.show(ResR.string.error_phone_number)
                return@applySingleDebouncing
            }
            val code = binding.etCode.text?.toString()?.trim() ?: ""
            if (code.isNullOrEmpty()) {
                Toaster.show("请输入验证码")
                return@applySingleDebouncing
            }
            bindPhone(phone, code)
//            if (wxOpenId.isNotEmpty() && wxUnionId.isNotEmpty()) {
//                bindPhone(phone, wxOpenId = wxOpenId, wxUnionId = wxUnionId)
//                return@applySingleDebouncing
//            }

//            if (qqOpenId.isNotEmpty()) {
//                bindPhone(phone, qqOpenId = qqOpenId)
//                return@applySingleDebouncing
//            }

            // 说明微信和 QQ 的 openId 都是空的，直接结束当前的 activity
//            Toaster.show("绑定异常，请重试")
//            toLoginActivity()
        }

        loginViewModel.verificationCodeState.observe(this) { state ->
            dismissLoading()
            if (state == LoginViewModel.OK) {
                // 开始计时
                Logger.i("WX 发送验证码成功")
                startTimeTask()
            } else {
                binding.idGetCode.isEnabled = true
                Toaster.showShort(state)
            }
        }

        loginViewModel.loginState.observe(this) { result ->
            dismissLoading()
            if (result == LoginViewModel.SUCCESS) {
                MainServiceProvider.mainService.toMain(this)
            } else {
                Toaster.showShort("登录失败，请使用其他方式登录")
            }
        }
    }

    private fun startTimeTask() {
        cancelTimeTask()
        timer = timer(initialDelay = 0, period = 1000) {
            lifecycleScope.launch(Dispatchers.Main) {
                // 计时
                countDownTime++
                if (countDownTime < MAX_TIME) {
                    val timeFormat =
                        getString(ResR.string.input_code_count_down1, MAX_TIME - countDownTime)
                    binding.idGetCode.text = timeFormat
                    binding.idGetCode.isEnabled = false
                } else {
                    countDownTime = 0
                    cancelTimeTask()
                    binding.idGetCode.isEnabled = true
                    binding.idGetCode.text = getString(ResR.string.get_code)
                }
            }
        }
    }

    private fun cancelTimeTask() {
        timer?.cancel()
        binding.idGetCode.isEnabled = true
        binding.idGetCode.text = getString(ResR.string.get_code)
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelTimeTask()
    }

    private fun bindPhone(
        phone: String,
        code: String,
    ) {
        loginViewModel.bindPhone(phone, code, onError = { errorInfo ->
            runBlocking(Dispatchers.Main) {
                Toaster.show(errorInfo)
            }
        })
    }

    // 获取短信验证码
//    private fun getVerificationCode(
//        phone: String,
//        wxOpenId: String = "",
//        wxUnionId: String = "",
//        qqOpenId: String = ""
//    ) {
//        lifecycleScope.launch {
//            loginViewModel.getVerificationCode2(phone, onError = { errorInfo ->
//                runBlocking(Dispatchers.Main) {
//                    dismissLoading()
//                    Toaster.show(ResR.string.sms_send_failed)
//                }
//            }).collect { result ->
//                dismissLoading()
//                if (result.code == 0) {
//                    // 验证码发送成功，去填写验证码
//                    BindInputCodeActivity.start(
//                        this@BindPhoneActivity,
//                        phone,
//                        wxOpenId,
//                        wxUnionId,
//                        qqOpenId
//                    )
//                } else {
//                    Toaster.show(ResR.string.sms_send_failed)
//                }
//            }
//        }
//    }

    private fun toLoginActivity() {
        LoginActivity.start(this)
        finish()
    }

    companion object {
        private const val EXTRA_WX_OPENID = "wx_open_id"
        private const val EXTRA_WX_UNION_ID = "wx_union_id"
        private const val EXTRA_QQ_OPENID = "qq_open_id"
        fun start(context: Context) {
            val intent = Intent(context, BindPhoneActivity::class.java)
            context.startActivity(intent)
        }
//        fun start(context: Context, wxOpenId: String = "", wxUnionId: String = "", qqOpenId: String = "") {
//            val intent = Intent(context, BindPhoneActivity::class.java)
//            if (wxOpenId.isNotEmpty() && wxUnionId.isNotEmpty()) {
//                intent.putExtra(EXTRA_WX_OPENID, wxOpenId)
//                intent.putExtra(EXTRA_WX_UNION_ID, wxUnionId)
//                context.startActivity(intent)
//            } else if (qqOpenId.isNotEmpty()) {
//                intent.putExtra(EXTRA_QQ_OPENID, qqOpenId)
//                context.startActivity(intent)
//            }
//        }
    }
}