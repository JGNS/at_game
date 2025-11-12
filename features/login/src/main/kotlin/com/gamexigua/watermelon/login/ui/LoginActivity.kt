package com.gamexigua.watermelon.login.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.ClickUtils
import com.blankj.utilcode.util.RegexUtils
import com.bumptech.glide.Glide
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.iml.TTAdDislikeListener
import com.gamexigua.watermelon.core.base.iml.TTNativeExpressListener
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.LOGIN_ACTIVITY_LOGIN
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.common.constant.TencentConfig
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.core.model.user.QQLoginInfo
import com.gamexigua.watermelon.login.R
import com.gamexigua.watermelon.login.databinding.ActivityLoginBinding
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import com.squareup.moshi.Moshi
import com.tencent.tauth.IUiListener
import com.tencent.tauth.Tencent
import com.tencent.tauth.UiError
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Timer
import kotlin.concurrent.timer
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 主页
 */
@Route(path = LOGIN_ACTIVITY_LOGIN)
@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()
    private var isCheck = false
    private var mTencent: Tencent? = null
    private var timer: Timer? = null

    private var countDownTime = 0
    private var MAX_TIME = 60

    private var mTTAdNative: TTAdNative? = null
    private var mTTBannerAd: TTNativeExpressAd? = null

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, LoginActivity::class.java)
            context.startActivity(intent)
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.setStatusBarLightMode(this, false)
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolBarLayout)
        initAgreement()
        initListener()
        initQQLogin()

        binding.checkBox.setImageResource(R.mipmap.ic_agreement_default)
        binding.checkBox.setOnClickListener {
            isCheck = !isCheck
            if (isCheck) {
                binding.checkBox.setImageResource(R.mipmap.ic_agreement_select)
            } else {
                binding.checkBox.setImageResource(R.mipmap.ic_agreement_default)
            }
        }

        loginViewModel.loginState.observe(this) { result ->
            dismissLoading()
            if (result == LoginViewModel.SUCCESS) {
                MainServiceProvider.mainService.toMain(this)
            } else {
                Toaster.showShort(result)
                // 如果倒计时还在继续，则不重置按钮状态
                if (timer == null) {
                    binding.idGetCode.isEnabled = true
                }
            }
        }
        UserManager.getAppLiveData().observe(this) { app ->
            Logger.e("wLogo: $app")
            app?.let {
                Glide.with(this)
                    .load(app.wLogo)
                    .into(binding.idLoginLogo)
            }
        }
        var info = UserManager.getAppInfo()
        info?.let { app ->
            Glide.with(this)
                .load(app.wLogo)
                .into(binding.idLoginLogo)
        }
        initTTSDKConfig()
    }

    private fun initListener() {
        ClickUtils.applyGlobalDebouncing(binding.btnLogin) {
            toLogin()
        }

        binding.idGetCode.setOnClickListener {
            getVerificationCode()
        }

        binding.ivBack.setOnClickListener {
            finish()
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

        binding.etPhone.addTextChangedListener { editable ->
            val phoneLength = editable?.length ?: 0
            val codeLength = binding.etCode.length()
            binding.btnLogin.isEnabled = phoneLength == 11 && codeLength >= 4
        }

        binding.etCode.addTextChangedListener { editable ->
            val codeLength = editable?.length ?: 0
            val phoneLength = binding.etPhone.length()
            binding.btnLogin.isEnabled = phoneLength == 11 && codeLength >= 4
        }
    }

    private fun initAgreement() {
        val loginAgreement = getString(ResR.string.login_agreement)
        binding.cbAgreement.movementMethod = LinkMovementMethod.getInstance()
        val spaBuilder = SpannableStringBuilder(loginAgreement)
        val privacySpan = getString(ResR.string.login_privacy_agreement)
        val serviceSpan = getString(ResR.string.login_user_agreement)

        spaBuilder.setSpan(
            object : ClickableSpan() {
                override fun onClick(widget: View) {
                    // 跳转隐私政策协议页面
                    toWebPage(
                        AppConstant.WebUrl.PRIVACY_AGREEMENT,
                        showToolbar = true,
                        title = "隐私政策"
                    )
                }

                @RequiresApi(Build.VERSION_CODES.M)
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.color = ContextCompat.getColor(this@LoginActivity, ResR.color.color_747579)
                    ds.isUnderlineText = false
                    ds.clearShadowLayer()
                }

            }, spaBuilder.indexOf(privacySpan),
            spaBuilder.indexOf(privacySpan) + privacySpan.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spaBuilder.setSpan(
            object : ClickableSpan() {
                override fun onClick(widget: View) {
                    toWebPage(
                        AppConstant.WebUrl.USER_AGREEMENT,
                        showToolbar = true,
                        title = "用户协议"
                    )
                }

                @RequiresApi(Build.VERSION_CODES.M)
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.color = ContextCompat.getColor(this@LoginActivity, ResR.color.color_747579)
                    ds.isUnderlineText = false
                    ds.clearShadowLayer()
                }

            }, spaBuilder.indexOf(serviceSpan),
            spaBuilder.indexOf(serviceSpan) + serviceSpan.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.cbAgreement.setText(spaBuilder, TextView.BufferType.SPANNABLE)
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

    private fun toLogin() {
        val phone = binding.etPhone.text?.trim()?.toString() ?: ""
        val code = binding.etCode.text?.trim()?.toString() ?: ""
        val inviteCode = binding.etCodeInvite.text?.trim()?.toString() ?: ""
        if (!RegexUtils.isMobileSimple(phone)) {
            Toaster.showShort(ResR.string.error_phone_number)
            return
        }

        if (!isCheck) {
            Toaster.showShort(ResR.string.tips_read_user_agreement)
            return
        }

        showLoading()

        binding.idGetCode.isEnabled = false
        loginViewModel.loginByCode(phone, code,inviteCode)
    }

    private fun initQQLogin() {
        mTencent = Tencent.createInstance(
            TencentConfig.QQ_APP_ID,
            applicationContext,
            "com.tencent.login.fileprovider"
        )
        Tencent.setIsPermissionGranted(true, Build.MODEL)
    }

    private val qqCallback = object : IUiListener {
        override fun onComplete(response: Any) {
            dismissLoading()
            val qqLoginResult = response.toString()
            if (qqLoginResult.isEmpty()) {
                return
            }

            val moshi = Moshi.Builder().build()
            val qqLoginInfo = moshi.adapter(QQLoginInfo::class.java).fromJson(qqLoginResult)
            val qqOpenId = qqLoginInfo?.openid ?: ""
            if (qqOpenId.isNotEmpty()) {
//                loginViewModel.qqLogin(qqOpenId, onError = { resultCode, resultMessage ->
//                    runBlocking {
//                        if (resultCode == 100) {
//                            BindPhoneActivity.start(this@LoginActivity, qqOpenId = qqOpenId)
//                            finish()
//                        } else {
//                            Toaster.showShort(resultMessage)
//                        }
//                    }
//                })
            } else {
                // QQ 登录失败
                Toaster.showShort(ResR.string.qq_login_failed)
            }
        }

        override fun onError(error: UiError?) {
            Logger.i("onError: $error")
            dismissLoading()
        }

        override fun onCancel() {
            dismissLoading()
            Toaster.showShort(ResR.string.auth_cancel)
        }

        override fun onWarning(code: Int) {
            Logger.i("onWarning code: $code")
            dismissLoading()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Tencent.onActivityResultData(requestCode, resultCode, data, qqCallback);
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
        mTTBannerAd?.destroy()
        mTTBannerAd = null
        mTTAdNative = null
    }

    private fun initTTSDKConfig() {
        if (Channel.getDefault().closeAD()) {
            return
        }

        binding.expressContainer.removeAllViews()
        // 获取屏幕宽度的dp值
        val adWidth = px2dp(resources.displayMetrics.widthPixels.toFloat())
        val adHeight = adWidth * (50f / 320f)
        mTTAdNative = TTAdSdk.getAdManager().createAdNative(this)
        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.LOGIN_BANNER)
            .setAdCount(1)
            .setExpressViewAcceptedSize(adWidth.toFloat(), adHeight)
            .build()
        mTTAdNative?.loadBannerExpressAd(adSlot, object : TTAdNative.NativeExpressAdListener {
            override fun onError(code: Int, message: String?) {
                if (lifecycle.currentState == Lifecycle.State.STARTED) {
                    binding.expressContainer.removeAllViews()
                }
            }

            override fun onNativeExpressAdLoad(ads: MutableList<TTNativeExpressAd>?) {
                if (ads.isNullOrEmpty()) {
                    return
                }
                mTTBannerAd?.destroy()
                mTTBannerAd = ads.first()
                mTTBannerAd?.setSlideIntervalTime(30 * 1000)
                bindAdListener(mTTBannerAd!!)
                mTTBannerAd?.render()
            }
        })
    }

    private fun bindAdListener(ad: TTNativeExpressAd) {
        ad.setExpressInteractionListener(object : TTNativeExpressListener() {
            override fun onRenderSuccess(view: View?, width: Float, height: Float) {
                binding.expressContainer.removeAllViews()
                binding.expressContainer.addView(view)
            }
        })

        ad.setDislikeCallback(this, object : TTAdDislikeListener() {
            override fun onSelected(position: Int, value: String?, enforce: Boolean) {
                binding.expressContainer.removeAllViews()
            }
        })
    }
}