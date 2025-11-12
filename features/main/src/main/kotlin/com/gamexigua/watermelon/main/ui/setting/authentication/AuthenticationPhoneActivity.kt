package com.gamexigua.watermelon.main.ui.setting.authentication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ClickUtils
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ext.countDownCoroutines
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.main.databinding.ActivityAuthenticationPhoneBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 修改实名认证信息验证
 */
@AndroidEntryPoint
class AuthenticationPhoneActivity : BaseActivity<ActivityAuthenticationPhoneBinding>() {

    private val viewModel by viewModels<AuthenticationViewModel>()
    private var countDownJob: Job? = null

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        val phone = UserManager.getUserInfo()?.phone ?: ""

        if (phone.isNotEmpty()) {
            val phoneReplace = phone.replaceRange(3, 7, "****")
            binding.authenticationUpdatePhoneTv.text = phoneReplace
        }

        binding.authenticationUpdateNameEt.doOnTextChanged { text, _, _, _ ->
            binding.authenticationPhoneNextTv.isEnabled = !text.isNullOrEmpty()
        }

        ClickUtils.applyGlobalDebouncing(binding.authenticationPhoneGetTv) {
            binding.authenticationPhoneGetTv.isEnabled = false
            startCountDown()
        }

        ClickUtils.applyGlobalDebouncing(binding.authenticationPhoneNextTv) {
            showLoading()
            lifecycleScope.launch {
                val smsCode = binding.authenticationUpdateNameEt.text.toString()
                val phone = UserManager.getUserInfo()?.phone ?: ""
                viewModel.checkSmsCode(phone, smsCode, onError = { errorInfo ->
                    runBlocking(Dispatchers.Main) {
                        dismissLoading()
                        Toaster.showShort(errorInfo)
                    }
                }).collect {
                    dismissLoading()
                    // 校验成功
                    AuthenticationActivity.start(this@AuthenticationPhoneActivity)
                    finish()
                }
            }
        }
    }

    private fun startCountDown() {
        getVerificationCode()

        countDownJob = countDownCoroutines(60, lifecycleScope, onTick = { time ->
            val timeFormat = getString(ResR.string.input_code_count_down1, time)
            binding.authenticationPhoneGetTv.text = timeFormat
        }) {
            binding.authenticationPhoneGetTv.isEnabled = true
            binding.authenticationPhoneGetTv.text = "点击重试"
        }
    }

    private fun getVerificationCode() {
        lifecycleScope.launch {
            val phone = UserManager.getUserInfo()?.phone ?: ""
            viewModel.getVerificationCode(phone, onError = { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    Toaster.showShort(errorInfo)
                }
            }).collect { result ->
                if (result.code == 0) {
                    Toaster.show(ResR.string.sms_send_success)
                } else {
                    Toaster.show(result.message)
                }
            }
        }
    }

    override fun showFlotBallAd() = false

    override fun onDestroy() {
        super.onDestroy()
        countDownJob?.cancel()
        countDownJob = null
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, AuthenticationPhoneActivity::class.java)
            context.startActivity(intent)
        }
    }
}