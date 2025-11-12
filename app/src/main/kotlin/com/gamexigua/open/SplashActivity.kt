package com.gamexigua.open

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ScreenUtils
import com.blankj.utilcode.util.SizeUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.CSJAdError
import com.bytedance.sdk.openadsdk.CSJSplashAd
import com.bytedance.sdk.openadsdk.TTAdConstant
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTAppDownloadListener
import com.gamexigua.open.databinding.ActivitySplashBinding
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.core.res.R as Ress
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * splash 启动页
 */
@SuppressLint("CustomSplashScreen", "PrivatePropertyName")
class SplashActivity : BaseActivity<ActivitySplashBinding>() {

    // 开屏广告加载超时时间,建议大于3000,这里为了冷启动第一次加载到广告并且展示,示例设置了3000ms
    private val AD_TIME_OUT = 3000
    private var mSplashAd: CSJSplashAd? = null

    private lateinit var mTTAdNative: TTAdNative
    private var mForceGoMain = false
    private var countDownTimer: CountDownTimer? = null

    override fun initView(savedInstanceState: Bundle?) {
        if (intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT != 0) {
            finish()
            return
        }
        //同步关于我们的logo
        val flavor = BuildConfig.FLAVOR
        AppConstant.FLAVOR = flavor
        val logoRes = when (flavor) {
            "at" -> Ress.mipmap.img_splash_at
            "gh" -> Ress.mipmap.img_splash_gh
            "hl" -> {Ress.mipmap.img_splash_hl}
            else -> Ress.mipmap.img_splash_at
        }
        binding.logo.setImageResource(logoRes)
        when (flavor){
            "hl" -> binding.root.setBackgroundColor(getColor(com.gamexigua.open.R.color.color_0d))
            else -> binding.root.setBackgroundColor(getColor(R.color.color_6def79))
        }
        AppConstant.AppName = getString(com.gamexigua.open.R.string.app_name)
        AppConstant.APP_KEY_OPEN = BuildConfig.app_key
        AppConstant.DOMIN_OPEN = BuildConfig.BASE_URL
        AppConstant.WX_APP_ID_OPEN = BuildConfig.wx_app_id
        AppConstant.WX_SECRET_OPEN = BuildConfig.wx_app_secret
        AppConstant.WEIXIN_REFERER = BuildConfig.wx_referer

        Log.i("ChannelCheck", "buildType = ${flavor}:${BuildConfig.BUILD_TYPE}")
        Log.i("ChannelCheck", "AppName = ${AppConstant.AppName}")
        Log.i("ChannelCheck", "APP_KEY_OPEN = ${AppConstant.APP_KEY_OPEN}")
        Log.i("ChannelCheck", "BASE_URL = ${AppConstant.DOMIN_OPEN}")
        Log.i("ChannelCheck", "wx_app_id = ${AppConstant.WX_APP_ID_OPEN}")
        Log.i("ChannelCheck", "wx_app_secret = ${AppConstant.WX_SECRET_OPEN}")
        Log.i("ChannelCheck", "wx_referer = ${AppConstant.WEIXIN_REFERER}")
        BarUtils.setStatusBarLightMode(this, true)
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.countdownView)

        binding.countdownView.setOnClickListener {
            goToMainActivity()
        }

        // 华为屏蔽开屏广告
        if (!Channel.getDefault().closeAD()) {
            // 需要判断是否已经加载穿山甲广告了, 也就是同意协议了
            val privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
            if (privacyStatus) {
                loadSplashAD()
            } else {
                lifecycleScope.launch {
                    delay(1000)
                    goToMainActivity()
                }
            }
        } else {
            lifecycleScope.launch {
                delay(1000)
                goToMainActivity()
            }
        }
    }

    // 加载开屏广告
    private fun loadSplashAD() {
        mTTAdNative = TTAdSdk.getAdManager().createAdNative(this)

        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getRealMetrics(dm)

        val screenWidth = ScreenUtils.getScreenWidth()
        val screenHeight = ScreenUtils.getScreenHeight()
        val screenWidthDp = SizeUtils.px2dp(screenWidth.toFloat())
        val screenHeightDp = SizeUtils.px2dp(screenHeight.toFloat())

        val splashHeightPx = screenHeight
        val splashWidthPx = screenWidth

        val splashHeightDp = screenHeightDp
        val splashWidthDp = screenWidthDp

        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.SPLASH)
            .setExpressViewAcceptedSize(splashWidthDp.toFloat(), splashHeightDp.toFloat())
            .setImageAcceptedSize(splashWidthPx, splashHeightPx)
            .build()
        mTTAdNative.loadSplashAd(adSlot, object : TTAdNative.CSJSplashAdListener {
            override fun onSplashLoadSuccess(p0: CSJSplashAd?) {
                binding.countdownView.visibility = View.VISIBLE
            }

            override fun onSplashLoadFail(csjadError: CSJAdError?) {
                Logger.i("onSplashLoadFail: ${csjadError}")
                lifecycleScope.launch {
                    delay(1000)
                    goToMainActivity()
                }
            }

            override fun onSplashRenderSuccess(csjSplashAd: CSJSplashAd?) {
                if (csjSplashAd == null) {
                    return
                }

                if (!this@SplashActivity.isFinishing) {
                    binding.splashContainer.removeAllViews()
                    mSplashAd = csjSplashAd
                    mSplashAd?.hideSkipButton()
                    mSplashAd?.showSplashView(binding.splashContainer)

                    if (mSplashAd?.interactionType == TTAdConstant.INTERACTION_TYPE_DOWNLOAD) {
                        setDownloadListener(mSplashAd!!)
                    }

                    startJumpCountDownTimer()
                }
            }

            override fun onSplashRenderFail(p0: CSJSplashAd?, p1: CSJAdError?) {
                goToMainActivity()
            }

        }, AD_TIME_OUT)
    }

    private fun setDownloadListener(mSplashAd: CSJSplashAd) {
        mSplashAd.setDownloadListener(object : TTAppDownloadListener {
            private var hasShow = false
            override fun onIdle() {
            }

            override fun onDownloadActive(p0: Long, p1: Long, p2: String?, p3: String?) {
                if (!hasShow) {
                    hasShow = true
                    // Toaster.showShort("下载中...")
                }
            }

            override fun onDownloadPaused(p0: Long, p1: Long, p2: String?, p3: String?) {
                // Toaster.showShort("下载暂停...")
            }

            override fun onDownloadFailed(p0: Long, p1: Long, p2: String?, p3: String?) {
                // Toaster.showShort("下载失败...")
            }

            override fun onDownloadFinished(p0: Long, p1: String?, p2: String?) {
                // Toaster.showShort("下载完成...")
            }

            override fun onInstalled(p0: String?, p1: String?) {
                // Toaster.showShort("安装完成...")
            }
        })
    }

    private fun goToMainActivity() {
        stopJumpCountDownTimer()
        MainServiceProvider.toMain(this)
        finish()
    }

    /**
     * 显示锁屏 View
     */
    private fun startJumpCountDownTimer() {
        if (countDownTimer == null) {
            countDownTimer = object : CountDownTimer(5000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val time = millisUntilFinished / 1000
                    binding.countdownView.text = "跳过 $time"
                }

                override fun onFinish() {
                    // 直接跳首页
                    goToMainActivity()
                }
            }
            countDownTimer?.start()
        }
    }

    private fun stopJumpCountDownTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    override fun onResume() {
        if (mForceGoMain) {
            goToMainActivity()
        }
        super.onResume()
    }

    override fun onStop() {
        super.onStop()
        mForceGoMain = true
    }

    override fun onDestroy() {
        stopJumpCountDownTimer()
        mSplashAd = null
        super.onDestroy()
    }
}