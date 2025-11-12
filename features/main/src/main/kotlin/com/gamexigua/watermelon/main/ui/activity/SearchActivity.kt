package com.gamexigua.watermelon.main.ui.activity

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.alibaba.android.arouter.facade.annotation.Route
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.QuickAdapterHelper
import com.chad.library.adapter.base.loadState.LoadState
import com.chad.library.adapter.base.loadState.trailing.TrailingLoadStateAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.iml.TTAdDislikeListener
import com.gamexigua.watermelon.core.base.iml.TTNativeExpressListener
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.SpaceFilter
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_SEARCH
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.model.game.PlayTopGame
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.ActivitySearchBinding
import com.gamexigua.watermelon.main.viewmodel.SearchViewModel
import com.orhanobut.logger.Logger
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.model.game.GameInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * 搜索页面
 */
@Route(path = MAIN_ACTIVITY_SEARCH)
@AndroidEntryPoint
class SearchActivity : BaseActivity<ActivitySearchBinding>() {

    private val viewModel by viewModels<SearchViewModel>()
    private lateinit var searchAdapter: BaseQuickAdapter<GameInfo, QuickViewHolder>
    private lateinit var searchAdapterHelper: QuickAdapterHelper
    private var mTTAdNative: TTAdNative? = null
    private var mTTAd: TTNativeExpressAd? = null

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        initEveryonePlaying()
        initSearchGame()

        // 获取广告信息
        initTTSDKConfig()

        binding.editSearch.filters = arrayOf(SpaceFilter())
    }

    override fun onPause() {
        super.onPause()
        hideKeyboard()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        currentFocus?.let {
            imm.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.editSearch.postDelayed({
            binding.editSearch.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.editSearch, InputMethodManager.SHOW_IMPLICIT)
        }, 100)
    }

    private fun initEveryonePlaying() {
        binding.recyclerViewEveryonePlaying.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerViewEveryonePlaying.addItemDecoration(object :
            RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                //这里是关键，需要根据你有几列来判断
                val position = parent.getChildAdapterPosition(view) // item position
                val column = position % 2 // item column
                if (column == 0) {
                    outRect.left = dp2px(10f)
                    outRect.right = dp2px(5f)
                } else {
                    outRect.left = dp2px(5f)
                    outRect.right = dp2px(10f)
                }
                outRect.bottom = dp2px(5f)
            }
        })

        val adapter = object : BaseQuickAdapter<PlayTopGame, QuickViewHolder>() {
            override fun onBindViewHolder(
                holder: QuickViewHolder,
                position: Int,
                item: PlayTopGame?
            ) {
                holder.setText(R.id.tv_game_name, item?.name)
                holder.getView<ImageView>(R.id.iv_game_icon).load(item?.logoUrl) {
                    val radius = dp2px(3f)
                    transformations(RoundedCornersTransformation(radius.toFloat()))
                }
            }

            override fun onCreateViewHolder(
                context: Context,
                parent: ViewGroup,
                viewType: Int
            ): QuickViewHolder {
                return QuickViewHolder(R.layout.item_search_play_top, parent)
            }
        }

        adapter.setOnItemClickListener { _, _, position ->
            adapter.getItem(position)?.let { playTopGame ->
//                GameDetailServiceProvider.toGameDetail(this, playTopGame.gameId)
            }
        }

        binding.recyclerViewEveryonePlaying.adapter = adapter

//        lifecycleScope.launch {
//            viewModel.getPlayTop().collectLatest { playTopList ->
//                adapter.submitList(playTopList)
//            }
//        }
    }

    private fun initSearchGame() {
        binding.recyclerViewSearch.layoutManager = LinearLayoutManager(this)

        binding.recyclerViewSearch.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                outRect.left = dp2px(20f)
                outRect.bottom = dp2px(12f)
                if (parent.getChildAdapterPosition(view) == 0) {
                    outRect.top = dp2px(15f)
                }
            }
        })

        searchAdapter = object : BaseQuickAdapter<GameInfo, QuickViewHolder>() {
            override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: GameInfo?) {
                holder.setText(R.id.tv_game_name, item?.name)
                holder.getView<ImageView>(R.id.iv_game_icon).load(item?.logo) {
                    val radius = dp2px(5f)
                    transformations(RoundedCornersTransformation(radius.toFloat()))
                }
            }

            override fun onCreateViewHolder(
                context: Context,
                parent: ViewGroup,
                viewType: Int
            ): QuickViewHolder {
                return QuickViewHolder(R.layout.item_search_result, parent)
            }
        }

        searchAdapter.setOnItemClickListener { adapter, _, position ->
            adapter.getItem(position)?.gameID?.let { gameID ->
                GameDetailServiceProvider.toGameDetail(this, gameID)
            }
        }

        // 加载更多
        searchAdapterHelper =
            QuickAdapterHelper.Builder(searchAdapter)
                .setTrailingLoadStateAdapter(object : TrailingLoadStateAdapter.OnTrailingListener {
                    override fun onFailRetry() {
                        Logger.i("onFailRetry")
                    }

                    override fun onLoad() {
                        // 加载更多
                        loadMoreSearchGame()
                    }
                }).build()

        binding.recyclerViewSearch.adapter = searchAdapterHelper.adapter

        // 监听输入法搜索按钮
        binding.editSearch.setOnTextChangedListener { searchGameName ->
            if (searchGameName.isNotEmpty()) {
                searchGame(searchGameName)
            } else {
                binding.recyclerViewSearch.visibility = View.INVISIBLE
                viewModel.searchText = ""
            }
        }

        binding.editSearch.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchGame(v.text.toString())
                return@setOnEditorActionListener false
            }
            return@setOnEditorActionListener false
        }

    }

    private fun searchGame(searchText: String) {
        if (searchText.isEmpty()) {
            Toaster.showShort("请输入搜索内容")
            return
        }

        // 不能连续搜索两个相同的内容,除了加载更多
        if (viewModel.searchText == searchText) {
            return
        }

        lifecycleScope.launch {
            viewModel.searchGame("", searchText, onError = { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    Toaster.showShort(errorInfo)
                }
            }).collectLatest { searchGameList ->
                if (searchGameList.isNotEmpty()) {
                    searchAdapter.submitList(searchGameList)
                    if (binding.recyclerViewSearch.visibility != View.VISIBLE) {
                        binding.recyclerViewSearch.visibility = View.VISIBLE
                    }

                    val searchGameCount = searchGameList.size
                    searchAdapterHelper.trailingLoadState =
                        LoadState.NotLoading(searchGameCount != 10)
                } else {
                    Toaster.showShort("暂无此游戏")
                }
            }
        }
    }

    /**
     * 加载更多
     */
    private fun loadMoreSearchGame() {
        lifecycleScope.launch {
            viewModel.loadMoreSearchGame(onError = { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    Toaster.showShort(errorInfo)
                    searchAdapterHelper.trailingLoadState = LoadState.Error(Error(errorInfo))
                }
            }).collectLatest { searchGameList ->
                if (searchGameList.isNotEmpty()) {
                    searchAdapter.addAll(searchGameList)
                }

                val searchGameCount = searchGameList.size
                searchAdapterHelper.trailingLoadState = LoadState.NotLoading(searchGameCount != 10)
            }
        }
    }

    private fun initTTSDKConfig() {
        if (Channel.getDefault().closeAD()) {
            return
        }

        binding.expressContainer.removeAllViews()

        // 获取屏幕宽度的dp值
        val adWidth = px2dp(resources.displayMetrics.widthPixels.toFloat())
        val adHeight = adWidth * (150f / 300f)

        mTTAdNative = TTAdSdk.getAdManager().createAdNative(this)
        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.BANNER_QUEUE)
            .setAdCount(1)
            .setExpressViewAcceptedSize(adWidth.toFloat(), adHeight)
            .build()

        mTTAdNative?.loadBannerExpressAd(adSlot, object : TTAdNative.NativeExpressAdListener {
            override fun onError(code: Int, message: String?) {
                binding.expressContainer.removeAllViews()
            }

            override fun onNativeExpressAdLoad(ads: MutableList<TTNativeExpressAd>?) {
                if (ads.isNullOrEmpty()) {
                    return
                }
                // 如果旧广告对象不使用了，在替换成新广告对象前，必须进行销毁，否则可能导致多个广告对象同时存在，影响SSR
                mTTAd?.destroy()
                mTTAd = ads.first()
                mTTAd?.setSlideIntervalTime(30 * 1000)
                bindAdListener(mTTAd!!)
                mTTAd?.render()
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

    override fun onDestroy() {
        super.onDestroy()
        binding.recyclerViewSearch.adapter = null
        binding.recyclerViewEveryonePlaying.adapter = null
        mTTAd?.destroy()
        mTTAd = null
    }
}