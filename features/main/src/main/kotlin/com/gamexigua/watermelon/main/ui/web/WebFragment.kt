package com.gamexigua.watermelon.main.ui.web

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.widget.LinearLayout
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.alipay.sdk.app.PayTask
import com.blankj.utilcode.util.AppUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdConstant
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTRewardVideoAd
import com.gamexigua.watermelon.channel.Channel
import com.hjq.toast.Toaster
import com.just.agentweb.AgentWeb
import com.just.agentweb.WebChromeClient
import com.gamexigua.watermelon.core.base.event.WebMessageEvent
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.ui.view.AndroidWebViewInterface
import com.gamexigua.watermelon.core.base.ui.view.AndroidWebViewInterfaceListener
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
import com.gamexigua.watermelon.core.res.databinding.FragmentWebBinding
import com.gamexigua.watermelon.main.PayResult
import com.google.gson.Gson
import com.just.agentweb.WebViewClient
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject


@AndroidEntryPoint
class WebFragment : BaseBindingFragment<FragmentWebBinding>() {

    private lateinit var agentWeb: AgentWeb
    private val viewModel by viewModels<WebViewModel>()
    private var uploadMessageAboveL: ValueCallback<Array<Uri>>? = null
    private var mDialogListener: DialogListener? = null

    /**
     * 为了避免会收到web重复事件
     */
    private val orderNumberList = arrayListOf<String>()

    override fun initView(view: View, savedInstanceState: Bundle?) {
        val webUrl = arguments?.getString(EXTRA_URL) ?: ""

        initAgentWeb(webUrl)

        viewModel.queryOrderIsPaySuccess.observe(viewLifecycleOwner) { orderJSONObject ->
            val isPaySuccess = orderJSONObject.getBoolean("isPaySuccess")
            if (isPaySuccess) {
                // 支付成功
                Toaster.show("支付成功")
                viewModel.refreshUserInfo()

                // TODO:// 查询订单信息,然后上报
                this.mDialogListener?.buySuccess()
            } else {
                Toaster.show("支付失败")
            }
        }
    }

    private fun initAgentWeb(webUrl: String) {
        val layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        agentWeb = AgentWeb.with(this)
            .setAgentWebParent(binding.webContainer, layoutParams)
            .useDefaultIndicator(-1, 3)//设置进度条颜色与高度，-1为默认值，高度为2，单位为dp。
            .setWebChromeClient(object : WebChromeClient() {

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    uploadMessageAboveL = filePathCallback
                    openImageChooserActivity()
                    return true
                }

            })
            .setWebViewClient(WebViewClient2(context))
            .createAgentWeb()
            .get()


        val params = arguments?.getString(EXTRA_PARAMS) ?: ""
        if (params.isEmpty()) {
            agentWeb.urlLoader?.loadUrl(webUrl)
        } else {
            agentWeb.urlLoader?.postUrl(webUrl, params.toByteArray())
        }

        val androidInterface = AndroidWebViewInterface(mAndroidInterfaceListener)
        agentWeb.jsInterfaceHolder.addJavaObject("android", androidInterface)
        agentWeb.webCreator?.webView?.overScrollMode = WebView.OVER_SCROLL_NEVER
        agentWeb.agentWebSettings?.webSettings?.useWideViewPort = true
        addOnBackPressed(viewLifecycleOwner) {
            val canGoBack = agentWeb.webCreator.webView.canGoBack()
//            if (canGoBack) {
//                agentWeb.back()
//            }
            activity?.finish()

            return@addOnBackPressed canGoBack
        }
    }

    override fun onResume() {
        agentWeb.webLifeCycle.onResume()
        super.onResume()
    }

    override fun onPause() {
        agentWeb.webLifeCycle.onPause()
        super.onPause()
    }

    private val mAndroidInterfaceListener = object : AndroidWebViewInterfaceListener() {
        //        window.android.getUserData("xxx")//h5这样调用，给原生发消息，原生在这里定义接口，接收数据
        // agentWeb.jsAccessEntrace.quickCallJs("jsMethodName", data)//给h5发消息
        override fun isTurnOnAntiAddiction(data: String): String {
            if (data == "open") {
                return "0"
            }
            return "0"
        }


        override fun getUserData(data: String): String {
            when (data) {
                "token" -> {
                    return TokenManager.getToken() ?: ""
                }

                "userid" -> {
                    return UserManager.getUserInfo()?.userId ?: ""
                }

                "phone" -> {
                    return UserManager.getUserInfo()?.phone ?: ""
                }

                "statusBarHeight" -> {
                    return BarUtils.getStatusBarHeight(requireActivity()).toString()
                }

                "AtSyncUserInfo" -> {
                    try {
                        var info = LoginResponse(
                            accessToken = TokenManager.getToken()!!,
                            refreshToken = TokenManager.getRefreshToken()!!,
                            expiresIn = TokenManager.getExpiresIn()!!,
                            deviceId = Channel.getDefault().oaid,
                            user = UserManager.getUserInfo()
                        )
                        val json = Gson().toJson(info)
                        Log.i("AtSyncUserInfo", "发送给H5：JSON:$json")
                        //{"accessToken":"accessToken","deviceId":"146c5d7c-5cb3-43c5-adcc-a192c766c502","expiresIn":1762508855,"refreshToken":"refreshToken",
                        // "user":{"avatar":"https://thirdwx.qlogo.cn/mmopen/vi_32/132","channelCode":"","duration":0,"expires":0,"idCard":"","inviteCode":"2IETFAALSQRG",
                        // "level":1,"nickname":"时间仍在，是我们飞逝","openID":"ohhnV6zMFi36o3vHf-6uX5b68-oM","orders":0,"phone":"182****1043","realName":"",
                        // "unionID":"on6DR68hkwhEi_XfHrlW02hsqTFM","userId":"u1c38e2da60a96d0"}}
                        json ?: "{}"
                        return json
                    } catch (e: Exception) {
                        Log.e("AtSyncUserInfo", "发送给H5：JSON 出错: ${e.message}", e)
                        "{}"
                        return "{}"
                    }
//                    val json = Gson().toJson(
//                        UserManager.getLoginInfo()
//                            .apply { this?.deviceId = Channel.getDefault().oaid })

                }

                "ad_position" -> {
                    return PayEntrancePosition.USER_CENTER_PAGE_MEMBER_PRIVILEGE_ITEM.toString()
                }
            }

            return ""
        }

        override fun tellAndroidBuryData(
            resultCode: Int,
            tellAndroidBuryData: String,
            productData: String
        ) {
            Logger.i("tellAndroidBuryData")
        }

        override fun setNavBarStyle(params: Int) {
            lifecycleScope.launch(Dispatchers.Main) {
                BarUtils.setStatusBarLightMode(activity!!, params != 0)
            }
        }

        override fun weiXinPay(payInfo: String) {
            Logger.e("weiXinPay  weiXinPay:$payInfo")//H5返回来的url
            if (AppUtils.isAppInstalled("com.tencent.mm")) {
                val hashMap = HashMap<String, String>()
                hashMap["Referer"] = AppConstant.WEIXIN_REFERER
                val newUrl =
                    StringBuilder()
                        .append(payInfo)
                        .append("&")
                        .append("token=")
                        .append(TokenManager.getToken())
                        .toString()
                Logger.e("weiXinPay  newUrl:$newUrl")
                lifecycleScope.launch(Dispatchers.Main) {
                    agentWeb.webCreator?.webView?.loadUrl(newUrl, hashMap)
                }
            } else {
                Toaster.show("请先安装微信")
            }
        }

        override fun isPayOrderResult(result: String) {
            // 需要单独去查询是否支付成功
            // 轮询去查是否支付成功
            kotlin.runCatching {
                /**
                 * 1. 通过json解析出订单号
                 * 2. 通过订单号去查询订单状态
                 * 3. 如果订单状态是支付成功，则刷新用户信息
                 */
                val orderJSONObject = JSONObject(result)
                val orderNumber = orderJSONObject.getString("order_no")
                if (!orderNumber.isNullOrEmpty()) {
                    /**
                     * orderNumberList 的作用是为了防止 isPayOrderResult 重复调用
                     */
                    if (!orderNumberList.contains(orderNumber)) {
                        orderNumberList.add(orderNumber)
                        viewModel.rotationQueryOrderState(orderJSONObject)
                    }
                }
            }
        }

        override fun back() {
            // 校验 from
            lifecycleScope.launch(Dispatchers.Main) {
                if (arguments?.getInt(EXTRA_FROM) == 1) {
                    // 说明来自于 dialog
                    mDialogListener?.back()
                } else {
                    activity?.finish()
                }
            }
        }

        override fun startShowAdvert(advertId: String) {
            // 加载第三方广告
            lifecycleScope.launch(Dispatchers.Main) {
                loadAdvertising(advertId)
            }
        }

        override fun setInfo(info: String) {
            val jsonObject = JSONObject(info)
            val cmd = jsonObject.getString("cmd") ?: ""
            if (cmd == "mission") {
                val missionKind = jsonObject.getInt("mission_kind")
                when (missionKind) {
                    5 -> {
                        lifecycleScope.launch {
                            // 签到观看的视频广告位id
                            loadAdvertising("953923477", isSign = true)
                        }
                    }

                    4 -> {
                        toWebPage(AppConstant.WebUrl.CARD_MALL_URL)
                        activity?.finish()
                    }

                    1, 3 -> {
                        // 跳转云游戏页面
                        val webMessageEvent = WebMessageEvent()
                        webMessageEvent.missionKind = missionKind
                        EventBus.getDefault().post(webMessageEvent)
                        activity?.finish()
                    }
                }
            } else if (cmd == "web") {
                val event = jsonObject.getString("event")
                if (event == "coin_good") {
                    toWebPage(AppConstant.WebUrl.PANGDA_COIN_URL)
                }
            } else if (cmd == "alipay_native_state") {
                runCatching {
                    jsonObject.getJSONObject("event")
                }.onSuccess { eventJSONObject ->
                    appPay(eventJSONObject)
                }.onFailure {
                    lifecycleScope.launch(Dispatchers.Main) {
                        Toaster.show("支付失败，请稍后再试")
                    }
                }
            } else {
                // 切换到主线程
                lifecycleScope.launch(Dispatchers.Main) {
                    this@WebFragment.mDialogListener?.info(info)
                }
            }
        }

        override fun refreshUserInfo() {
            viewModel.refreshUserInfo()
        }
    }

    private fun openImageChooserActivity() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "image/*"
        startActivityForResult(
            Intent.createChooser(intent, "Image Chooser"),
            FILE_CHOOSER_RESULT_CODE
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_RESULT_CODE) {
            onActivityResultAboveL(resultCode, data)
        }
    }

    private fun onActivityResultAboveL(resultCode: Int, intent: Intent?) {
        var array = arrayOf<Uri>()

        if (resultCode == Activity.RESULT_OK) {
            if (intent != null) {
                val dataString = intent.dataString
                val clipData = intent.clipData
                if (clipData != null) {
                    for (i in 0 until clipData.itemCount) {
                        val item = clipData.getItemAt(i)
                        array += item.uri
                    }
                }

                if (dataString != null) {
                    array += Uri.parse(dataString)
                }
            }
        }
        uploadMessageAboveL?.onReceiveValue(array)
        uploadMessageAboveL = null
    }

    /**
     * 加载穿山甲激励视频广告
     * @param isSign 是否是签到
     */
    private fun loadAdvertising(advertId: String, isSign: Boolean = false) {
        val ttAdNative = TTAdSdk.getAdManager().createAdNative(activity)

        val userId = UserManager.getUserInfo()?.userId ?: ""

        val build = AdSlot.Builder()
            .setCodeId(advertId)
            .setSupportDeepLink(true)
            .setUserID(userId)
            .setMediaExtra(advertId)
            .setOrientation(TTAdConstant.VERTICAL)
            .build()

        ttAdNative.loadRewardVideoAd(build, object : TTAdNative.RewardVideoAdListener {
            override fun onError(errorCode: Int, errorMessage: String?) {
                Logger.i("loadRewardVideoAd onError: $errorCode errorMessage: $errorMessage")
                Toaster.show("视频观看失败")
            }

            override fun onRewardVideoAdLoad(ttRewardVideoAd: TTRewardVideoAd?) {
                ttRewardVideoAd?.showRewardVideoAd(activity)
                ttRewardVideoAd?.setRewardAdInteractionListener(object :
                    TTRewardVideoAd.RewardAdInteractionListener {
                    override fun onAdShow() {

                    }

                    override fun onAdVideoBarClick() {
                    }

                    override fun onAdClose() {
                    }

                    override fun onVideoComplete() {
                    }

                    override fun onVideoError() {
                    }

                    override fun onRewardVerify(
                        rewardVerify: Boolean,
                        p1: Int,
                        p2: String?,
                        p3: Int,
                        p4: String?
                    ) {
                        Logger.i("onRewardVerify rewardVerify: $rewardVerify")
                        // 可以去签到了
//                        if (rewardVerify) {
                        if (isSign) {
                            viewModel.everyDaySign(signSuccess = {
                                // 签到成功, 刷新网页
                                agentWeb.urlLoader.reload()
                            })
                        } else {
                            agentWeb.urlLoader.reload()
                        }
//                        }
                    }

                    override fun onRewardArrived(p0: Boolean, p1: Int, p2: Bundle?) {
                    }

                    override fun onSkippedVideo() {
                    }
                })

            }

            override fun onRewardVideoCached() {
            }

            override fun onRewardVideoCached(ttRewardVideoAd: TTRewardVideoAd?) {
            }
        })
    }

    companion object {
        private const val EXTRA_URL = "key"
        private const val EXTRA_PARAMS = "params"
        private const val EXTRA_AD_POSITION = "ad_position"

        /**
         * 1. 来自于dialog
         */
        private const val EXTRA_FROM = "from"

        private const val FILE_CHOOSER_RESULT_CODE = 10000

        fun newInstance(url: String, params: String, adPosition: String): WebFragment {
            val webFragment = WebFragment()
            webFragment.arguments = Bundle().apply {
                putString(EXTRA_URL, url)
                putString(EXTRA_PARAMS, params)
                putString(EXTRA_AD_POSITION, adPosition)
            }
            return webFragment
        }

        fun newInstance(url: String, from: Int): WebFragment {
            val webFragment = WebFragment()
            webFragment.arguments = Bundle().apply {
                putString(EXTRA_URL, url)
                putInt(EXTRA_FROM, from)
            }
            return webFragment
        }
    }

    interface DialogListener {
        fun back()

        fun buySuccess()

        fun info(info: String)
    }

    fun setDialogListener(dialogListener: DialogListener) {
        this.mDialogListener = dialogListener
    }

    private fun appPay(paramsInfo: JSONObject) {
        lifecycleScope.launch {
            viewModel.appPay(paramsInfo) { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    Toaster.show(errorInfo)
                }
            }.collect { result ->
                doAliPay(result.url, result.orderNumber)
            }
        }
    }

    private fun doAliPay(orderInfo: String, orderNumber: String) {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                val alipay = PayTask(activity)
                alipay.payV2(orderInfo, true)
            }

            val payResult = PayResult(result)
            val resultStatus = payResult.resultStatus
            if (TextUtils.equals(resultStatus, "9000")) {
                // 查询服务端是否支付成功
                val orderJSONObject = JSONObject()
                orderJSONObject.put("order_no", orderNumber)
                orderJSONObject.put("isPaySuccess", false)
                viewModel.rotationQueryOrderState(orderJSONObject)
            } else {
                // 支付失败，或者放弃支付
                Toaster.show("支付失败")
            }
        }
    }
}

