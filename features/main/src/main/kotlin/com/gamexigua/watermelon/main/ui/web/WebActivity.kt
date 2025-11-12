package com.gamexigua.watermelon.main.ui.web

import android.os.Bundle
import android.view.View
import androidx.fragment.app.commit
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AD_ID
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.GAME_ID
import com.gamexigua.watermelon.core.common.constant.KEY_PARAMS
import com.gamexigua.watermelon.core.common.constant.KEY_PAY_ENTRANCE_APP_DATA
import com.gamexigua.watermelon.core.common.constant.KEY_SHOW_TOOLBAR
import com.gamexigua.watermelon.core.common.constant.KEY_TITLE
import com.gamexigua.watermelon.core.common.constant.KEY_WEB_FROM
import com.gamexigua.watermelon.core.common.constant.KEY_WEB_URL
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_WEB
import com.gamexigua.watermelon.core.common.constant.POSITION
import com.gamexigua.watermelon.core.common.constant.WebFrom
import com.gamexigua.watermelon.core.common.provider.IServerRoomServiceProvider
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.ActivityWebBinding
import dagger.hilt.android.AndroidEntryPoint

@Route(path = MAIN_ACTIVITY_WEB)
@AndroidEntryPoint
class WebActivity : BaseActivity<ActivityWebBinding>() {

    @JvmField
    @Autowired(name = KEY_WEB_URL)
    var webUrl = ""

    @JvmField
    @Autowired(name = KEY_PAY_ENTRANCE_APP_DATA)
    var payEntranceAppBean: PayEntranceAppBean? = null

    @JvmField
    @Autowired(name = KEY_SHOW_TOOLBAR)
    var showToolBar = false

    @JvmField
    @Autowired(name = KEY_TITLE)
    var title = ""

    @JvmField
    @Autowired(name = KEY_PARAMS)
    var params = ""

    @JvmField
    @Autowired(name = KEY_WEB_FROM)
    var webFrom = -1

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.setStatusBarLightMode(this, true)
        ARouter.getInstance().inject(this)

        if (webFrom == WebFrom.FROM_REMOTE_KAOPUYUN) {
            // 因为是靠谱云远程的时候直接跳转过来, 所以需要断开远程连接
            IServerRoomServiceProvider.close()
        }

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        binding.toolbarTitle.text = title

        if (showToolBar) {
            binding.toolbar.visibility = View.VISIBLE
            BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        } else {
            binding.toolbar.visibility = View.GONE
        }

        var finalWebUrl = ""
        var adPosition = ""

        if (webUrl.isNotEmpty()) {
            finalWebUrl = webUrl
        } else if (payEntranceAppBean != null) {
            finalWebUrl = distributionWebUrl(payEntranceAppBean!!)
            adPosition = payEntranceAppBean!!.position.toString()
        }

        val webFragment = WebFragment.newInstance(finalWebUrl, params, adPosition)
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            add(R.id.fragment_container_view, webFragment)
        }
    }

    private fun distributionWebUrl(payEntranceAppBean: PayEntranceAppBean): String {
        val urlStringBuilder = StringBuilder().append(payEntranceAppBean.payUrl)
        if (payEntranceAppBean.payUrl.contains("gameStore/index.html#/detail")) {
            urlStringBuilder
                .append("?")
                .append(GAME_ID)
                .append("=")
                .append(payEntranceAppBean.channelIds)
                .append("&")
                .append(POSITION)
                .append("=")
                .append(payEntranceAppBean.position)
        } else if (payEntranceAppBean.payUrl.contains(AppConstant.WEB_BASE_URL_SHOP)) {
            urlStringBuilder
                .append("?")
                .append(AD_ID)
                .append("=")
                .append(payEntranceAppBean.id)
                .append("&")
                .append(POSITION)
                .append("=")
                .append(payEntranceAppBean.position)
        }

        return urlStringBuilder.toString()
    }

    override fun showFlotBallAd(): Boolean {
        return false
    }
}