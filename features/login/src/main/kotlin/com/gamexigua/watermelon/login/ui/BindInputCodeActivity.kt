package com.gamexigua.watermelon.login.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ClickUtils
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ext.countDownCoroutines
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.ui.view.VerificationCodeView
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.login.databinding.ActivityInputCodeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import com.gamexigua.watermelon.core.res.R as ResR

@AndroidEntryPoint
class BindInputCodeActivity : BaseActivity<ActivityInputCodeBinding>() {

    private var countDownJob: Job? = null
    private val loginViewModel by viewModels<LoginViewModel>()
    private val phone by lazy {
        intent.getStringExtra(EXTRA_PHONE) ?: ""
    }

    private val wxOpenId by lazy {
        intent.getStringExtra(EXTRA_WX_OPENID) ?: ""
    }

    private val wxUnionId by lazy {
        intent.getStringExtra(EXTRA_WX_UNION_ID) ?: ""
    }

    private val qqOpenId by lazy {
        intent.getStringExtra(EXTRA_QQ_OPENID) ?: ""
    }

    companion object {
        private const val EXTRA_WX_OPENID = "wx_open_id"
        private const val EXTRA_WX_UNION_ID = "wx_union_id"
        private const val EXTRA_QQ_OPENID = "qq_open_id"
        private const val EXTRA_PHONE = "phone"

        fun start(context: Context, phone: String, wxOpenId: String = "", wxUnionId: String = "", qqOpenId: String = "") {
            val intent = Intent(context, BindInputCodeActivity::class.java)
            intent.putExtra(EXTRA_PHONE, phone)

            if (wxOpenId.isNotEmpty() && wxUnionId.isNotEmpty()) {
                intent.putExtra(EXTRA_WX_OPENID, wxOpenId)
                intent.putExtra(EXTRA_WX_UNION_ID, wxUnionId)
            } else if (qqOpenId.isNotEmpty()) {
                intent.putExtra(EXTRA_QQ_OPENID, qqOpenId)
            }
            context.startActivity(intent)
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.setStatusBarLightMode(this, false)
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

        ClickUtils.applySingleDebouncing(binding.tvCodeTime) {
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
                    bindPhoneWithCode(phone, content)
                }
            }
        }
    }

    private fun bindPhoneWithCode(phone: String, code: String) {
        lifecycleScope.launch {
            loginViewModel.bindPhoneWithCode(phone, code, wxOpenId, wxUnionId, qqOpenId, onError = { errorInfo ->
                runBlocking {
                    dismissLoading()
                    Toaster.showShort(errorInfo)
                }
            })
        }
    }

    private fun createObserve() {
        loginViewModel.verificationCodeState.observe(this) { result ->
            dismissLoading()
            if (result == LoginViewModel.SUCCESS) {
                startCountDown()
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
                Toaster.showShort("账号登录异常")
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