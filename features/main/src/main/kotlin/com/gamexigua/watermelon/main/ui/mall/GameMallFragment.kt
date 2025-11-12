package com.gamexigua.watermelon.main.ui.mall

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.LinearLayout
import com.just.agentweb.AgentWeb
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.ui.view.AndroidWebViewInterface
import com.gamexigua.watermelon.core.base.ui.view.AndroidWebViewInterfaceListener
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.main.databinding.FragmentMallBinding
import com.orhanobut.logger.Logger
import org.json.JSONObject

class GameMallFragment : BaseBindingFragment<FragmentMallBinding>() {

    private val gameStore = "${AppConstant.WEB_BASE_URL_SHOP}/gameStore/index.html"
    private lateinit var agentWeb: AgentWeb

    override fun initView(view: View, savedInstanceState: Bundle?) {
        val layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

        agentWeb = AgentWeb.with(this)
            .setAgentWebParent(binding.webViewContainer, layoutParams)
            .useDefaultIndicator(-1, 3)//设置进度条颜色与高度，-1为默认值，高度为2，单位为dp。
            .createAgentWeb()
            .ready()
            .go(gameStore)

        val androidInterface = AndroidWebViewInterface(mAndroidInterfaceListener)
        agentWeb.jsInterfaceHolder.addJavaObject("android", androidInterface)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
            agentWeb.webCreator?.webView?.overScrollMode = WebView.OVER_SCROLL_NEVER
        }
        agentWeb.agentWebSettings?.webSettings?.useWideViewPort = true
    }

    override fun onResume() {
        agentWeb.webLifeCycle.onResume()
        super.onResume()

        addOnBackPressed(viewLifecycleOwner) {
            val canGoBack = agentWeb.webCreator.webView.canGoBack()
            if (canGoBack) {
                agentWeb.back()
            }

            return@addOnBackPressed canGoBack
        }
    }

    override fun onPause() {
        agentWeb.webLifeCycle.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        agentWeb.webLifeCycle.onDestroy()
        super.onDestroyView()
    }


    private val mAndroidInterfaceListener = object : AndroidWebViewInterfaceListener() {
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
            }

            return ""
        }

        override fun tellAndroidBuryData(resultCode: Int, tellAndroidBuryData: String, productData: String) {
            Logger.i("tellAndroidBuryData")
        }

        override fun setNavBarStyle(params: Int) {

        }

        override fun isPayOrderResult(result: String) {
            // 游戏商城订单支付成功
            val price = kotlin.runCatching {
                (JSONObject(result).getJSONArray("price_list")[0] as JSONObject).getDouble("price")
            }.getOrNull()

            if (price != null) {
                // TODO:// 这个是最终的付款价格 需要上传到抖音或者快手平台
            }
        }

        override fun setInfo(info: String) {
            val jsonObject = JSONObject(info)
            val cmd = jsonObject.getString("cmd") ?: ""
            if (cmd == "web") {
                val event = jsonObject.getString("event")
                if (event == "coin_good") {
                    toWebPage(AppConstant.WebUrl.PANGDA_COIN_URL)
                }
            }
        }
    }
}