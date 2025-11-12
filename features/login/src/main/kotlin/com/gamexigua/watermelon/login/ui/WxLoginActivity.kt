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
import com.alibaba.android.arouter.facade.annotation.Route
import com.bumptech.glide.Glide
import com.gamexigua.watermelon.core.base.event.WXLoginEvent
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.LOGIN_ACTIVITY_LOGIN_WX
import com.gamexigua.watermelon.core.common.constant.TencentConfig
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.login.R
import com.gamexigua.watermelon.login.databinding.ActivityLoginWxBinding
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import com.tencent.mm.opensdk.modelbase.BaseResp
import com.tencent.mm.opensdk.modelmsg.SendAuth
import com.tencent.mm.opensdk.openapi.IWXAPI
import com.tencent.mm.opensdk.openapi.WXAPIFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 主页
 */
@Route(path = LOGIN_ACTIVITY_LOGIN_WX)
@AndroidEntryPoint
class WxLoginActivity : BaseActivity<ActivityLoginWxBinding>() {
    private var wxapi: IWXAPI? = null
    private val loginViewModel: LoginViewModel by viewModels()
    private var isCheck = false

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, WxLoginActivity::class.java)
            context.startActivity(intent)
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.setStatusBarLightMode(this, false)
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolBarLayout)
        initAgreement()

        wxapi = WXAPIFactory.createWXAPI(this, TencentConfig.WX_APP_ID, false)
        wxapi?.registerApp(TencentConfig.WX_APP_ID)

        binding.checkBox.setImageResource(R.mipmap.ic_agreement_default)
        binding.checkBox.setOnClickListener {
            isCheck = !isCheck
            if (isCheck) {
                binding.checkBox.setImageResource(R.mipmap.ic_agreement_select)
            } else {
                binding.checkBox.setImageResource(R.mipmap.ic_agreement_default)
            }
        }

        binding.btnWxLogin.setOnClickListener {
            if (!isCheck) {
                Toaster.showShort(ResR.string.tips_read_user_agreement)
                return@setOnClickListener
            }
            wxLogin()
        }

        binding.btnPhoneLogin.setOnClickListener {
            LoginActivity.start(this)
        }

        loginViewModel.loginState.observe(this) { result ->
            dismissLoading()
            if (result == LoginViewModel.SUCCESS) {
                if (loginViewModel.hasBindPhone){
                    MainServiceProvider.mainService.toMain(this)
                }else{
                    BindPhoneActivity.start(this)
                }
            } else {
                Toaster.showShort("登录失败，请使用其他方式登录")
            }
        }

        binding.ivBack.setOnClickListener {
            finish()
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
    }

    private fun wxLogin() {
//        showLoading()
        val req = SendAuth.Req()
        req.scope = "snsapi_userinfo"
        req.state = packageName
        wxapi?.sendReq(req)
        Logger.i("WX:发起微信登录" + req.state)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public fun onWXLoginSuccessEvent(event: WXLoginEvent) {
        Logger.i("WX:微信登录结果：${event}")
        dismissLoading()
        if (event.isSuccess) {
            Logger.i("WX:微信登录成功授权码：${event.wxResultCode},邀请码：${binding.etCode.text.toString()}")
            loginViewModel.wxLogin(
                event.wxResultCode,
                binding.etCode.text.toString(),
                onError = { resultCode, resultMessage ->
                    runBlocking {
                        Toaster.showShort(resultMessage)
                    }
                })
        } else {
            when (event.errorCode) {
                BaseResp.ErrCode.ERR_USER_CANCEL -> {
                    Toaster.showShort(ResR.string.auth_cancel)
                }

                BaseResp.ErrCode.ERR_AUTH_DENIED -> {
                    Toaster.showShort(ResR.string.auth_cancel)
                }

                TencentConfig.WX_GET_ACCESS_TOKEN_FAILED -> {
                    Toaster.showShort(ResR.string.weixin_login_failed)
                }
            }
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
                    ds.color = ContextCompat.getColor(this@WxLoginActivity, ResR.color.color_747579)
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
                    ds.color = ContextCompat.getColor(this@WxLoginActivity, ResR.color.color_747579)
                    ds.isUnderlineText = false
                    ds.clearShadowLayer()
                }

            }, spaBuilder.indexOf(serviceSpan),
            spaBuilder.indexOf(serviceSpan) + serviceSpan.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.cbAgreement.setText(spaBuilder, TextView.BufferType.SPANNABLE)
    }

    override fun onDestroy() {
        super.onDestroy()
        wxapi?.detach()
    }
}