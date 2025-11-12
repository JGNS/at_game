package com.gamexigua.watermelon.login.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ext.countDownCoroutines
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.ui.view.VerificationCodeView
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.LOGIN_ACTIVITY_REGISTER
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.core.res.R as ResR
import com.gamexigua.watermelon.login.databinding.ActivityInputCodeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job

@Route(path = LOGIN_ACTIVITY_REGISTER)
@AndroidEntryPoint
class InputCodeActivity : BaseActivity<ActivityInputCodeBinding>() {

    private var countDownJob: Job? = null
    private val loginViewModel by viewModels<LoginViewModel>()
    private val phone by lazy {
        intent.getStringExtra(EXTRA_PHONE) ?: ""
    }

    companion object {
        private const val EXTRA_PHONE = "phone"
        fun start(context: Context, phone: String) {
            val intent = Intent(context, InputCodeActivity::class.java)
            intent.putExtra(EXTRA_PHONE, phone)
            context.startActivity(intent)
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.setStatusBarLightMode(this, true)
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolBarLayout)
        initListener()
        createObserve()
        if (!(phone.isEmpty() || phone.length < 11)) {
            val phoneFormat = phone.replaceRange(3, 7, "****")
            binding.tvMessage.text = "验证码发送至 $phoneFormat"
        }
    }

    private fun initListener() {
        startCountDown()

        binding.ivBack.setOnClickListener {
            finish()
        }

        binding.tvCodeTime.setOnClickListener {
            if (countDownJob?.isCompleted == true) {
                startCountDown()
                loginViewModel.getVerificationCode(phone)
            }
        }

        binding.verificationCodeInput.onCodeFinishListener = object : VerificationCodeView.OnCodeFinishListener {
            override fun onTextChange(view: View?, content: String?) = Unit

            override fun onComplete(view: View?, content: String?) {
                if (!content.isNullOrEmpty()) {
                    showLoading()
                    loginViewModel.loginByCode(phone, content,"")
                }
            }
        }
    }

    private fun createObserve() {
        loginViewModel.verificationCodeState.observe(this) { result ->
            dismissLoading()
            if (result == LoginViewModel.SUCCESS) {
                Toaster.showShort("短信发送成功")
            } else {
                countDownJob?.cancel()
                Toaster.showShort(result)
            }
        }

        loginViewModel.loginState.observe(this) { result ->
            dismissLoading()
            if (result == LoginViewModel.SUCCESS) {
                MainServiceProvider.mainService.toMain(this)
            } else {
                Toaster.showShort(result)
            }
        }
    }

    private fun startCountDown() {
        countDownJob = countDownCoroutines(60, lifecycleScope, onTick = { time ->
            val timeFormat = getString(ResR.string.input_code_count_down, time)
            binding.tvCodeTime.text = timeFormat
        }) {
            binding.tvCodeTime.text = "点击重试"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownJob?.cancel()
        countDownJob = null
    }
}