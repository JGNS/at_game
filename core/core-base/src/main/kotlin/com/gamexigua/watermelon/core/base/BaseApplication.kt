package com.gamexigua.watermelon.core.base

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.multidex.MultiDexApplication
import com.bytedance.sdk.openadsdk.stub.activity.Stub_Standard_Portrait_Activity
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.channel.ChannelConst
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.base.utils.LogUtil
import com.gamexigua.watermelon.core.base.utils.TTAdSdkUtils
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.hjq.toast.Toaster
import com.tencent.mmkv.MMKV
import jonathanfinerty.once.Once
import me.jessyan.autosize.AutoSizeConfig
import me.jessyan.autosize.onAdaptListener
import me.jessyan.autosize.unit.Subunits
import me.jessyan.autosize.utils.ScreenUtils

abstract class BaseApplication : MultiDexApplication() {

    companion object {
        // 全局Context
        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context

        @SuppressLint("StaticFieldLeak")
        lateinit var application: BaseApplication
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        context = base
        application = this
    }

    override fun onCreate() {
        super.onCreate()
        LogUtil.init()

        // 初始化 Toast 框架
        Toaster.init(this)
        Toaster.setDebugMode(false)

        MMKV.initialize(this)
        Once.initialise(this)

        initAutoSize()

        initChannel()

        initTTAdSdk()

        initHmcpSDK()
    }

    private fun initAutoSize() {
        AutoSizeConfig.getInstance()
            .setCustomFragment(true)
            .setExcludeFontScale(true)
            .setLog(false)
            .setDesignWidthInDp(375)
            .unitsManager
            .setSupportSP(false)
            .setDesignSize(1626.0f, 750.0f)
            .supportSubunits = Subunits.MM

        AutoSizeConfig.getInstance().setOnAdaptListener(object : onAdaptListener {
            override fun onAdaptBefore(target: Any?, activity: Activity?) {
                // 使用下面的代码，可以解决横竖屏切换布局
                if (activity != null) {
                    val screenWidth = ScreenUtils.getScreenSize(activity)[0]
                    val screenHeight = ScreenUtils.getScreenSize(activity)[1]
                    AutoSizeConfig.getInstance().setScreenWidth(screenWidth)
                    AutoSizeConfig.getInstance().setScreenHeight(screenHeight)
                    val orientation = activity.resources.configuration.orientation
                    if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
                        AutoSizeConfig.getInstance()
                            .setDesignWidthInDp(667)
                            .setDesignHeightInDp(360)
                    } else {
                        AutoSizeConfig.getInstance()
                            .setDesignWidthInDp(360)
                            .setDesignHeightInDp(667)
                    }
                }
            }

            override fun onAdaptAfter(target: Any?, activity: Activity?) = Unit
        })

        // 穿山甲激励视频页面不适配
        AutoSizeConfig.getInstance()
            .externalAdaptManager
            .addCancelAdaptOfActivity(Stub_Standard_Portrait_Activity::class.java)
    }

    /**
     * 初始化渠道id
     */
    private fun initChannel() {
        val channel = getChannel()
        if (!channel.isNullOrEmpty()) {
            Channel.getDefault().init(this, channel)
        } else {
            Channel.getDefault().init(this, ChannelConst.TEST)
        }

        val privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
        if (privacyStatus) {
            Channel.getDefault().initOAID(this)
        }
    }

    abstract fun getChannel(): String?

    /**
     * 穿山甲 SDK
     */
    private fun initTTAdSdk() {
        if (!Channel.getDefault().closeAD()) {
            val privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
            if (privacyStatus) {
                TTAdSdkUtils.start(this)
            }
        }
    }

    /**
     * {
     *               'accessKey': '44ed8c51ba7eb8e1a08761543ad90b5f',
     *               'accessKeyId': '615a1227dc8',
     *               'gamePkName': 'GTAV',
     *               'gameName': '洛圣都5',
     *               'gameId': '123456',
     *               'channelName': 'szlk',
     *               'userId': '65d7ff1a09664cbba0722de6',
     *               'playTime': 1000000,
     *               'userToken': '65d7ff1a09664cbba0722de6',
     *               'priority': 48,
     *             }
     *
     *
     *             说明：
     *     1、联调期间不要使用正式 BID，测试 BID 的 GTAV 供联调使用。
     *     2、联调开始前请水哥提供回调地址。
     *     3、联调bid：697225a0599（麟可-x86-A-测试） 会调用 840 机房 3路资源，联调结束后归还。
     *     4、预计4月19日下午可完成新BID相应配置。
     *
     * 深圳麟可-x86-A-正式
     * BID：2feb92119f6
     * ApiToken：eb0e1ee0f02d1017bfe2451f534575b6
     * Appchannel：linkeA
     * accessKey：80659b43c145847c37bb84d19710809a
     * packageName：GTAV
     *
     * 麟可-x86-A-测试
     * BID：697225a0599
     * ApiToken：106d51724e9e039117b2362b02935e27
     * Appchannel：linkeA
     * accessKey：5130ab3ce7d31897222d017e4649e256
     * packageName：GTAV
     */
    // 初始化海马云sdk
    private fun initHmcpSDK() {
        val privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
        if (privacyStatus) {
            HmcpSdk.initSdk(this)
            AnTongSdk.initSdk(this)
        }
    }
}