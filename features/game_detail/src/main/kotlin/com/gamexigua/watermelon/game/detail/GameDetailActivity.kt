package com.gamexigua.watermelon.detail

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import coil.dispose
import coil.load
import coil.transform.RoundedCornersTransformation
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.ClickUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.iml.TTAdDislikeListener
import com.gamexigua.watermelon.core.base.iml.TTNativeExpressListener
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.RequestDeviceSuccess
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.base.utils.setOverScrollNever
import com.gamexigua.watermelon.core.common.constant.ARouterNavigation
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.GAME_DETAIL_ACTIVITY_HOME
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.common.constant.toMemberPrivilegePage
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.DialogServiceProvider
import com.gamexigua.watermelon.core.common.provider.IDispatchServiceProvider
import com.gamexigua.watermelon.core.common.provider.LoginServiceProvider
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.GameTag
import com.gamexigua.watermelon.core.model.game.Archive
import com.gamexigua.watermelon.core.model.game.GameBean
import com.gamexigua.watermelon.core.model.game.GameInfo
import com.gamexigua.watermelon.core.model.game.SignInfo
import com.gamexigua.watermelon.detail.databinding.ActivityGameDetailBinding
import com.gamexigua.watermelon.detail.ui.adapter.GameDetailBannerAdapter
import com.gamexigua.watermelon.detail.ui.adapter.GameDetailBannerAdapter2
import com.gamexigua.watermelon.detail.ui.dialog.CloudGameLogoutDialog
import com.gamexigua.watermelon.detail.ui.dialog.CloudGameReconnectDialog
import com.gamexigua.watermelon.detail.ui.dialog.GameDetailPromptDialog
import com.gamexigua.watermelon.detail.ui.dialog.RemoteReconnectDialog
import com.gamexigua.watermelon.game.detail.ui.dialog.InsufficientBalanceDialog
import com.hjq.toast.Toaster
import com.just.agentweb.AgentWeb
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@Suppress("DEPRECATION", "NewApi")
@Route(path = GAME_DETAIL_ACTIVITY_HOME)
@AndroidEntryPoint
class GameDetailActivity : BaseActivity<ActivityGameDetailBinding>() {

    @set:Inject
    internal lateinit var viewModelFactory: GameDetailViewModel.AssistedFactory

    private val gameDetailViewModel: GameDetailViewModel by viewModels<GameDetailViewModel> {
        val gameId = intent?.getStringExtra(EXTRA_GAME_ID)!!
        GameDetailViewModel.provideFactory(viewModelFactory, gameId)
    }

    private var tagAdapter: BaseQuickAdapter<String, QuickViewHolder>? = null
    private var inputAdapter: BaseQuickAdapter<String, QuickViewHolder>? = null

    //    private lateinit var game: Game
    private lateinit var game: GameBean

    private var mTTAdNative: TTAdNative? = null
    private var mTTBannerAd: TTNativeExpressAd? = null
    private var signInfo: SignInfo? = null
    private var archivelist: List<Archive> = mutableListOf()
    private var agentWeb: AgentWeb? = null

    private var isStart: Boolean = false

    companion object {

        private const val EXTRA_GAME_ID = "game_id"

        fun start(context: Context, gameId: String) {
            val intent = Intent(context, GameDetailActivity::class.java)
            intent.putExtra(EXTRA_GAME_ID, gameId)
            context.startActivity(intent)
        }
    }

    fun initDescView(gameBean: GameBean) {
        agentWeb = AgentWeb.with(this)
            .setAgentWebParent(binding.descContainer, FrameLayout.LayoutParams(-1, -1))
            .useDefaultIndicator() // 显示加载进度条
            .createAgentWeb()
            .ready()
            .go(null)
        loadSmartContent(gameBean.content)
    }

    fun isHtmlEmpty(html: String?): Boolean {
        if (html.isNullOrBlank()) return true
        val clean = html
            .replace("\\s+".toRegex(), "") // 去掉空白字符
            .replace("<p>", "", ignoreCase = true)
            .replace("</p>", "", ignoreCase = true)
            .replace("<br>", "", ignoreCase = true)
            .replace("<br/>", "", ignoreCase = true)
            .replace("<br />", "", ignoreCase = true)
        return clean.isBlank()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadSmartContent(content: String?) {
        val webView = agentWeb?.webCreator?.webView ?: return
//        Log.e(
//            "loadSmartContent",
//            "gameBean.content:$content"
//        )
        if (isHtmlEmpty(content)) {
            binding.descContainer.visibility = View.GONE
            Log.e(
                "loadSmartContent",
                "gameBean.content.isEmpty=true"
            )
            return
        }
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            loadWithOverviewMode = true
            useWideViewPort = true
        }

        val trimmed = content!!.trim()
        val isVideoUrl = trimmed.startsWith("http") && (
                trimmed.endsWith(".mp4") ||
                        trimmed.endsWith(".m3u8") ||
                        trimmed.endsWith(".webm")
                )

        val looksLikeHtml = trimmed.contains("<p") ||
                trimmed.contains("<img") ||
                trimmed.contains("<div") ||
                trimmed.contains("<video")
//        Log.e(
//            "loadSmartContent",
//            "isVideoUrl:$isVideoUrl,looksLikeHtml:$looksLikeHtml}"
//        )

        val html = when {
            isVideoUrl -> """
                <html>
                  <body style="margin:0;padding:0;background-color:#000;">
                    <video controls autoplay playsinline style="width:100%;height:100%;object-fit:contain;">
                      <source src="$trimmed" type="video/mp4">
                    </video>
                  </body>
                </html>
            """.trimIndent()

            looksLikeHtml -> trimmed

            else -> "<p>$trimmed</p>"
        }
//        Log.e(
//            "loadSmartContent",
//            "最终的html:${wrapHtmlContent(html)}"
//        )
        agentWeb?.urlLoader?.loadDataWithBaseURL(
            null,
            wrapHtmlContent(html),
            "text/html",
            "utf-8",
            null
        )
    }

    fun wrapHtmlContent(content: String): String {
        val style = """
        <style>
            body {
                background-color: #000000; /* 纯黑背景 */
                color: #d1d5db;            /* 浅灰文字，对应 Tailwind 的 text-gray-300 */
                margin: 0;
                padding: 20px;
                font-size: 40px;           /* 字体稍大 */
                line-height: 1.8;
                word-break: break-word;
            }
            p {
                text-align: left;
                margin: 0 0 1em 0;
            }
            img {
                max-width: 100%;
                height: auto;
                border-radius: 6px;
            }
            a {
                color: #60a5fa;            /* 蓝色链接 */
                text-decoration: none;
            }
            a:hover {
                text-decoration: underline;
            }
        </style>
    """.trimIndent()

        return """
        <html>
        <head>$style</head>
        <body>$content</body>
        </html>
    """.trimIndent()
    }


    override fun onResume() {
        agentWeb?.webLifeCycle?.onResume()
        gameDetailViewModel.getUserInfo()
        super.onResume()
    }

    override fun onPause() {
        agentWeb?.webLifeCycle?.onPause()
        super.onPause()
    }

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolBarLayout)
        createObserve()
        initTagRecyclerView()
//        initPicBanner()
//        initRecyclerViewImage()
        // loadFeedAd()

        binding.back.setOnClickListener {
            finish()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
//                launch {
//                    //2 获取getGameSign
//                    gameDetailViewModel.gameSignFlow.collect { info ->
//                        signInfo = info
////                        gameDetailViewModel.getArchive(info.gameID)
//                        gameDetailViewModel.getUserLast()
//                    }
//                }
//                launch {
//                    gameDetailViewModel.archiveFlow.collect { archives ->
//                        archivelist = archives
//                        gameDetailViewModel.getUserLast()
//                    }
//                }
//                launch {
//                    // 3 getUserLast
//                    gameDetailViewModel.lastPlayFlow.collect { lastPlay ->
//                        if (lastPlay != null && lastPlay.status == 1) {
//                            Toaster.show("游戏进行中，请稍等")
//                            return@collect
//                        }
//                        if (signInfo != null) {
//                            requestAnTongDeviceNew(signInfo!!, archivelist)
//                        }
//                    }
//                }
                launch {
                    //1 获取getConfig
                    gameDetailViewModel.configFlow.collect { configResp ->
                        val userInfo = UserManager.getUserInfo()
                        val duration = userInfo?.duration ?: 0 //剩余时长分钟  70
                        val expires =
                            userInfo?.expires ?: 0 //过期时间毫秒时间戳  1760609270253  2025-10-16 18:07:50
                        if (duration > 0 || expires > configResp.time) {  //1761187401648  2025-10-23 10:43:21
                            gameDetailViewModel.getGameSign()
                            gameDetailViewModel.getUserLast()
                        } else {
                            //需要充值
                            dismissLoading()
                            Logger.i("gameDetail: need recharge")
                            toMemberPrivilegePage(Channel.getDefault().isFreeTimeChannel)
                        }
                    }
                }

                launch {
                    combine(
                        gameDetailViewModel.gameSignFlow.distinctUntilChanged(),
                        gameDetailViewModel.lastPlayFlow.distinctUntilChanged()
                    ) { sign, lastPlay ->
                        Pair(sign, lastPlay)
                    }.distinctUntilChanged().collect { (sign, lastPlay) ->
                        sign?.let { s ->
                            if (lastPlay != null && lastPlay.status == 1) {
                                Toaster.show("游戏进行中，请稍等")
                                return@collect
                            }
                            if (!isStart) {
                                isStart = true
                                requestAnTongDeviceNew(s, emptyList()) // archivelist 不需要，传空列表即可
                            }

                        }
                    }
                }
            }
        }


        binding.btnFastPlay.setOnClickListener {
            // checkIsLogin
            val login = LoginServiceProvider.isLogin()
            if (login) {
                showLoading("正在获取配置信息...")
                val userInfo = UserManager.getUserInfo()!!
                if (!userInfo.idCard.isNullOrEmpty()) {
//                    dismissLoading()
                    //实名过
//                    val duration = userInfo.duration ?: 0 //剩余时长分钟
//                    val expires = userInfo.expires ?: 0 //过期时间毫秒时间戳
                    gameDetailViewModel.getConfig()
//                    if (duration > 0 || expires > System.currentTimeMillis()) {
//                        gameDetailViewModel.getGameSign()
//                    } else {
//                        //需要充值
//                        Logger.i("gameDetail: need recharge")
//                        toMemberPrivilegePage(Channel.getDefault().isFreeTimeChannel)
//                    }
//                    showBouncePrompt {
//                        gameDetailViewModel.fastPlay()
//                    }
                } else {
                    dismissLoading()
                    // 说明当前用户没有进行实名认证，需要去实名认证
                    MainServiceProvider.showAuthenticationDialog(this)
                }
//                showLoading("正在获取配置信息...")
//                gameDetailViewModel.checkUserAuthentication(authStatus = { status ->
//                    Logger.i("status: $status")
//                    if (status) {
//                        // 继续
//                        showBouncePrompt {
//                            gameDetailViewModel.fastPlay()
//                        }
//                    } else {
//                        dismissLoading()
//                        // 说明当前用户没有进行实名认证，需要去实名认证
//                        MainServiceProvider.showAuthenticationDialog(this)
//                    }
//                }
//                )
            } else {
                LoginServiceProvider.login(this)
            }
        }

//        ClickUtils.applyGlobalDebouncing(binding.btnReconnect) {
//            // 重连按钮
//            showLoading()
//            gameDetailViewModel.reconnectDevice()
//        }
//
//        ClickUtils.applyGlobalDebouncing(binding.btnLogout) {
//            // 注销机器
//            val logoutDialog = CloudGameLogoutDialog.show(this)
//            logoutDialog.setListener(object : CloudGameLogoutDialog.Listener {
//                override fun logout() {
//                    showLoading()
//                    gameDetailViewModel.logoutDevice()
//                }
//            })
//        }

//        binding.btnBuyGame.setOnClickListener {
//            val login = LoginServiceProvider.isLogin()
//            if (login) {
//                toGameMallPage()
//            } else {
//                LoginServiceProvider.login(this)
//            }
//        }
//
//        initTTSDKConfig()
    }

    fun requestAnTongDeviceNew(info: SignInfo, archivelist: List<Archive>) {
        AnTongSdk.initAnTongVideoView(this, info.appID)
        val userId = UserManager.getUserInfo()?.userId ?: ""
        val userToken = TokenManager.getToken()!!
        Logger.i("gameDetail 启动游戏:userId:$userId,userToken:$userToken,info:$info,")
        AnTongSdk.playNew(
            userId, userToken,
            info, archivelist, object : RequestDeviceSuccess {
                override fun onRequestDeviceSuccess() {
                    lifecycleScope.launch(Dispatchers.Main) {
                        isStart = false
                        dismissLoading()
                        DialogServiceProvider.dismissQueueDialog()
//                        IDispatchServiceProvider.onRequestDeviceSuccess()
                        ARouterNavigation.toAnTong(this@GameDetailActivity)
                    }
                }

                override fun onRequestDeviceFailed(errorMessage: String) {
                    lifecycleScope.launch(Dispatchers.Main) {
                        // 启动游戏失败
                        dismissLoading()
                        isStart = false
                        DialogServiceProvider.dismissQueueDialog()
                        if (errorMessage.contains("服务器繁忙")) {
                            Toaster.show("机器正在重启中，请稍候尝试")
                        } else {
                            Toaster.show(errorMessage)
                        }
                    }
                }

                override fun onStopPlay() {
                    isStart = false
                    // 重新发起调度链接
//                    IDispatchServiceProvider.reconnectDispatch()
                }
            })
    }

    private fun createObserve() {
        gameDetailViewModel.gameLiveData.observe(this) { game ->
            this.game = game
            AnTongSdk.gameBean=game
            setGameInfo()
        }

        gameDetailViewModel.loadingState.observe(this) { state ->
            if (!state.loadingDialogShow) {
                dismissLoading()
                Toaster.showShort(state.message)
            }
        }

        gameDetailViewModel.reconnectState.observe(this) { reconnectState ->
            when (reconnectState) {
                1 -> {
                    binding.btnReconnect.visibility = View.VISIBLE
                    binding.btnLogout.visibility = View.VISIBLE
                    binding.btnFastPlay.visibility = View.GONE
                }

                2 -> {
                    binding.btnReconnect.visibility = View.GONE
                    binding.btnLogout.visibility = View.GONE
                    binding.btnFastPlay.visibility = View.VISIBLE
                }

                3 -> {
                    dismissLoading()
                    showCloudGameReconnectDialog()
                }
            }
        }

        // 华为渠道包屏蔽商城按钮
//        if (!Channel.getDefault().closeGameMall()) {
//            lifecycleScope.launch {
//                gameDetailViewModel.getProductByGameId().collect { result ->
//                    binding.layoutGameMall.visibility = if (result) {
//                        View.VISIBLE
//                    } else {
//                        View.INVISIBLE
//                    }
//                }
//            }
//        }
    }

    private fun setGameInfo() {
//        val logoDetail2List = game.getLogoDetail2List()
        binding.ivGameIcon.load(game.coverImage) {
            val radius = SizeUtils.dp2Px(this@GameDetailActivity, 8)
            transformations(RoundedCornersTransformation(radius.toFloat()))
        }
        when (game.gameType) {
            1 -> binding.tvTag.text = "用户"
            2 -> binding.tvTag.text = "Steam"
            3 -> binding.tvTag.text = "Wegame"
        }

        binding.tvGameName.text = game.name
//        binding.tvGameIntroduction1.text = game.gameIntroduction1
//        if (game.gameIntroduction2.isNullOrEmpty()) {
//            binding.tvGameIntroduction2.text = game.gameIntroduction1
//        } else {
//            binding.tvGameIntroduction2.text = game.gameIntroduction2
//        }

//        binding.bannerViewPager.refreshData(logoDetail2List)

        tagAdapter?.submitList(game.tags)
        inputAdapter?.submitList(game.inputMethods)
        initDescView(game)
//        gameDetailBannerAdapter2.submitList(logoDetail2List)
    }

    private fun initTagRecyclerView() {
        tagAdapter = object : BaseQuickAdapter<String, QuickViewHolder>() {
            override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: String?) {
                holder.getView<TextView>(R.id.tv_tag).text = item
            }

            override fun onCreateViewHolder(
                context: Context,
                parent: ViewGroup,
                viewType: Int
            ): QuickViewHolder {
                return QuickViewHolder(R.layout.item_tag, parent)
            }
        }

        binding.recyclerViewTags.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                val dp5 = SizeUtils.dp2Px(this@GameDetailActivity, 5)
                outRect.set(0, 0, dp5, 0)
            }
        })

        binding.recyclerViewTags.setHasFixedSize(true)
        binding.recyclerViewTags.adapter = tagAdapter

        inputAdapter = object : BaseQuickAdapter<String, QuickViewHolder>() {
            override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: String?) {
                holder.getView<TextView>(R.id.tv_tag).text = item
            }

            override fun onCreateViewHolder(
                context: Context,
                parent: ViewGroup,
                viewType: Int
            ): QuickViewHolder {
                return QuickViewHolder(R.layout.item_tag, parent)
            }
        }

        binding.recyclerViewInput.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                val dp5 = SizeUtils.dp2Px(this@GameDetailActivity, 5)
                outRect.set(0, 0, dp5, 0)
            }
        })

        binding.recyclerViewInput.setHasFixedSize(true)
        binding.recyclerViewInput.adapter = inputAdapter
    }

//    private fun initPicBanner() {
//        val adapter = GameDetailBannerAdapter()
//
//        val margin = SizeUtils.dp2Px(binding.root.context, 15)
//        val leftRevealWidth = SizeUtils.dp2Px(binding.root.context, 0)
//        val rightRevealWidth = SizeUtils.dp2Px(binding.root.context, 0)
//        binding.bannerViewPager
//            .setCanLoop(false)
//            .setOrientation(ViewPager2.ORIENTATION_HORIZONTAL)
//            .setAdapter(adapter)
//            .setIndicatorVisibility(View.GONE)
//            .setPageMargin(margin)
//            .setRevealWidth(leftRevealWidth, rightRevealWidth)
//            .setCanLoop(true)
//            .setAutoPlay(true)
//            .setScrollDuration(500)
//            .setInterval(5000)
//            .setLifecycleRegistry(lifecycle)
//            .create()
//
//        binding.bannerViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
//            override fun onPageSelected(position: Int) {
//                gameDetailBannerAdapter2.setSelectPosition(position)
//            }
//        })
//        // 去除 Viewpage2 滑动到底部的阴影
//        (binding.bannerViewPager.getChildAt(0) as? ViewPager2)?.setOverScrollNever()
//    }

    private fun showCloudGameReconnectDialog() {
        // 显式弹窗
        val reconnectDialog = CloudGameReconnectDialog.show(this, "")
        reconnectDialog.setListener(object : CloudGameReconnectDialog.Listener {
            override fun reconnect() {
                // 回去重连,直接调用重连接口
                showLoading()
                gameDetailViewModel.reconnectHistoryDevice()
            }

            override fun switch() {
                showLoading()
                // 切换,所以先注销,再登录
                gameDetailViewModel.switchDevices()

            }
        })
    }

    override fun onDestroy() {
        agentWeb?.webLifeCycle?.onDestroy()
        super.onDestroy()
        binding.ivGameIcon.dispose()
        binding.tvGameName.text = null
        binding.recyclerViewTags.adapter = null
        binding.recyclerViewInput.adapter = null

//        for (datum in binding.bannerViewPager.data) {
//            if (datum is TTNativeExpressAd) {
//                datum.destroy()
//            }
//        }
        mTTBannerAd?.destroy()
        mTTBannerAd = null
        mTTAdNative = null
    }

    override fun refreshCloudGameConnectState() {
//        gameDetailViewModel.getCloudGameIsReconnect()
//
//        // 刷新用户信息
//        gameDetailViewModel.refreshUserInfo()
    }

    override fun resetConnectButtonStatus() {
//        gameDetailViewModel.setReconnectState(2)
    }

    override fun showInsufficientBalanceDialog() {
        val dialogFragment = InsufficientBalanceDialog().init(this)
        dialogFragment.show()
    }

    override fun showRemoteReconnectDialog() {
//        RemoteReconnectDialog.show(this, object : RemoteReconnectDialog.DialogListener {
//            override fun reconnect() {
//                // 重连
//                showLoading()
//                gameDetailViewModel.reconnectDevice()
//            }
//        })
    }

    private fun toGameMallPage() {
        val gameMallUrl = "${AppConstant.WEB_BASE_URL_SHOP}/gameStore/index.html#/detail"

        val stringBuilder = StringBuilder()
        stringBuilder.append(gameMallUrl)
        stringBuilder.append("?")
        stringBuilder.append("game_id").append("=").append(game.gameID)
        stringBuilder.append("&")
        stringBuilder.append("position").append("=").append(100013)

        toWebPage(webUrl = stringBuilder.toString())
    }

//    private fun showBouncePrompt(connect: () -> Unit) {
    // 先判断当前游戏是否需要提示
//        val game = gameDetailViewModel.gameLiveData.value
//        game ?: return
//
//        val showBouncePromptGameList =
//            MMKV.defaultMMKV().decodeStringSet(MMKVTag.SHOW_BOUNCE_PROMPT_GAME) ?: HashSet()
//
//        if (showBouncePromptGameList.contains(game.gameID.toString())) {
//            connect()
//            return
//        }

//        if (game.bounceSwitch == 0) {
//            connect()
//            return
//        }
//
//        if (game.bounceTitle.isNullOrEmpty() || game.bounceText.isNullOrEmpty()) {
//            connect()
//            return
//        }

//        GameDetailPromptDialog.show(this, game.bounceTitle!!, game.bounceText!!) { isCheck ->
//            if (isCheck) {
//                showBouncePromptGameList.add(game.ID.toString())
//                MMKV.defaultMMKV().encode(MMKVTag.SHOW_BOUNCE_PROMPT_GAME, showBouncePromptGameList)
//            }
//
//            connect()
//        }
//    }

//    private lateinit var gameDetailBannerAdapter2: GameDetailBannerAdapter2

//    private fun initRecyclerViewImage() {
//        binding.recyclerViewImage.layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
//        binding.recyclerViewImage.setHasFixedSize(true)
//        binding.recyclerViewImage.addItemDecoration(object : RecyclerView.ItemDecoration() {
//            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
//                val position = parent.getChildAdapterPosition(view)
//                if (position != 0) {
//                    outRect.left = SizeUtils.dp2Px(context = this@GameDetailActivity, 5)
//                }
//            }
//        })
//        gameDetailBannerAdapter2 = GameDetailBannerAdapter2()
//        gameDetailBannerAdapter2.setOnItemClickListener { _, _, position ->
//            gameDetailBannerAdapter2.setSelectPosition(position)
//            binding.bannerViewPager.currentItem = position
//        }
//        binding.recyclerViewImage.adapter = gameDetailBannerAdapter2
//    }

    private fun initTTSDKConfig() {
        if (Channel.getDefault().closeAD()) {
            return
        }

        binding.expressContainer.removeAllViews()
        // 获取屏幕宽度的dp值
        val adWidth = px2dp(resources.displayMetrics.widthPixels.toFloat())
        val adHeight = adWidth * (45f / 300f)
        mTTAdNative = TTAdSdk.getAdManager().createAdNative(this)
        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.GAME_DETAIL_BANNER)
            .setAdCount(1)
            .setExpressViewAcceptedSize(adWidth.toFloat(), adHeight)
            .build()
        mTTAdNative?.loadBannerExpressAd(adSlot, object : TTAdNative.NativeExpressAdListener {
            override fun onError(code: Int, message: String?) {
                Logger.i("loadBannerExpressAd onError code: $code message: $message lifecycle.currentState: ${lifecycle.currentState}")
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