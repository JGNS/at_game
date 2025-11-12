package com.gamexigua.watermelon.main.ui.home

import android.os.Bundle
import android.os.Looper
import android.view.View
import androidx.core.content.ContextCompat.getColor
import androidx.core.view.ViewCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdDislike
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.data.home.HomeEntity.Companion.ITEM_TYPE4
import com.gamexigua.watermelon.core.data.home.HomeEntity.Companion.ITEM_TYPE4_AD
import com.gamexigua.watermelon.main.databinding.FragmentGameBinding
import com.gamexigua.watermelon.main.ui.home.adapter.HomeAdapter
import com.gamexigua.watermelon.main.ui.home.decoration.HomeItemDecoration
import com.gamexigua.watermelon.main.ui.home.viewmodel.HomeGameViewModel
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.base.utils.setOverScrollNever
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.databinding.FragmentGame2Binding
import com.gamexigua.watermelon.main.ui.adapter.HorRvAdapter
import com.gamexigua.watermelon.main.ui.home.adapter.BannerAdapter
import com.gamexigua.watermelon.main.ui.home.adapter.HotGameAdapter
import com.gamexigua.watermelon.main.ui.home.adapter.Item8Child
import com.zhpan.bannerview.constants.IndicatorGravity
import com.zhpan.indicator.enums.IndicatorSlideMode
import com.zhpan.indicator.enums.IndicatorStyle
import dagger.hilt.android.AndroidEntryPoint
import java.util.logging.Handler
import javax.inject.Inject
import com.gamexigua.watermelon.core.res.R as CoreResR

/**
 * 首页游戏
 */
@AndroidEntryPoint
class HomeGameFragment : BaseBindingFragment<FragmentGame2Binding>() {

    private var recyclerViewDy = 0

    // 信息流广告
    private var ttNativeExpressAd: TTNativeExpressAd? = null

//    @set:Inject
//    internal lateinit var viewModelFactory: HomeGameViewModel.AssistedFactory
    private val viewModel by viewModels<HomeGameViewModel>()
//    {
//        val spareadId = arguments?.getInt(ARG_SPAREAD_ID) ?: 0
//        val position = arguments?.getInt(ARG_POSITION) ?: 0
//        HomeGameViewModel.provideFactory(viewModelFactory)
//    }

    private val adapter by lazy(LazyThreadSafetyMode.NONE) {
        HomeAdapter(lifecycle)
    }

    companion object {

//        private const val ARG_POSITION = "position"
//        private const val ARG_SPAREAD_ID = "spareadId"

        fun newInstance(): HomeGameFragment {
            val fragment = HomeGameFragment()
            val args = Bundle()
//            args.putInt(ARG_POSITION, position)
//            args.putInt(ARG_SPAREAD_ID, spareadId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        val context = binding.root.context
        val indicatorWidth = SizeUtils.dp2Px(context, 4)
        binding.bannerViewPager
            .setCanLoop(true)
            .setOrientation(ViewPager2.ORIENTATION_HORIZONTAL)
            .setPageMargin(SizeUtils.dp2Px(context, 15f))
            .setRevealWidth(SizeUtils.dp2Px(context, 0))
            .setIndicatorStyle(IndicatorStyle.ROUND_RECT)
            .setIndicatorSliderGap(SizeUtils.dp2Px(context, 3.5f))
            .setIndicatorSlideMode(IndicatorSlideMode.NORMAL)
            .setIndicatorHeight(indicatorWidth)
            .setIndicatorSliderColor(
                getColor(context, CoreResR.color.color_40_white),
                getColor(context, CoreResR.color.white)
            )
            .setIndicatorSliderWidth(SizeUtils.dp2Px(context, 10), indicatorWidth)
            .setIndicatorGravity(IndicatorGravity.END)
            .setIndicatorMargin(0, 0, SizeUtils.dp2Px(context, 28f), SizeUtils.dp2Px(context, 20))
//            .setAdapter(Item8Child())
            .setAdapter(BannerAdapter())
            .setInterval(3000)
            .setScrollDuration(500)
            .create()

        // 去除 Viewpage2 滑动到底部的阴影
        (binding.bannerViewPager.getChildAt(0) as? ViewPager2)?.setOverScrollNever()

        initAdapter()
    }

    val handler = android.os.Handler(Looper.getMainLooper())
    val runnable = object : Runnable {
        override fun run() {
            binding?.vpNew?.let {
                it.setCurrentItem(it.currentItem + 1, true)
                handler.postDelayed(this, 3000) // 3秒切换
            }
        }
    }

    override fun initData() {
//        viewModel.homeEntitysLiveData.observe(viewLifecycleOwner) { homeEntitys ->
//            adapter.submitList(homeEntitys)

        // 华为不会加载广告
//            if (!Channel.getDefault().closeAD()) {
//                val privacyStatus = MMKV.defaultMMKV().decodeBool(MMKVTag.KEY_PRIVACY_STATUS)
//                if (!homeEntitys.isNullOrEmpty() && privacyStatus) {
//                    val argPosition = arguments?.getInt(ARG_POSITION) ?: 0
//                    if (argPosition == 0) {
//                        loadFeedAD()
//                    }
//                }
//            }
//        }
        viewModel.banner.observe(viewLifecycleOwner) { bannerBeans ->
//            Logger.i("getBanner fragment接收到了更新：$bannerBeans")
            binding.bannerViewPager.refreshData(bannerBeans)
        }
        viewModel.gotGames.observe(viewLifecycleOwner) { hots ->
//            Logger.i("_hotGames fragment接收到了更新：$hots")
            val layoutManager = OffsetLinearLayoutManager(requireContext(), 2)
            binding.recyclerViewHot.addItemDecoration(HomeItemDecoration())
            binding.recyclerViewHot.layoutManager = layoutManager
            var adapter = HotGameAdapter(hots)
            binding.recyclerViewHot.adapter = adapter
//            binding.recyclerViewHot.refreshData(hots)
        }
        viewModel.moreGames.observe(viewLifecycleOwner) { hots ->
//            Logger.i("moreGames fragment接收到了更新：$hots")
            val layoutManager = OffsetLinearLayoutManager(requireContext(), 2)
            binding.recyclerViewMore.addItemDecoration(HomeItemDecoration())
            binding.recyclerViewMore.layoutManager = layoutManager
            var adapter = HotGameAdapter(hots)
            binding.recyclerViewMore.adapter = adapter
//            binding.recyclerViewHot.refreshData(hots)
        }
        viewModel.newGames.observe(viewLifecycleOwner) { hots ->
//            Logger.i("newGames fragment接收到了更新：$hots")
            binding.vpNew.adapter = HorRvAdapter(hots)
            binding.vpNew.orientation = ViewPager2.ORIENTATION_HORIZONTAL

//            val handler = android.os.Handler(Looper.getMainLooper())
//            val runnable = object : Runnable {
//                override fun run() {
//                    binding?.vpNew?.let {
//                        it.setCurrentItem(it.currentItem + 1, true)
//                        handler.postDelayed(this, 3000) // 3秒切换
//                    }
//                }
//            }
            handler.postDelayed(runnable, 3000)

//            val layoutManager = OffsetLinearLayoutManager(requireContext(), 2)
//            binding.recyclerViewNew.addItemDecoration(HomeItemDecoration())
//            binding.recyclerViewNew.layoutManager = layoutManager
//            var adapter = HotGameAdapter(hots)
//            binding.recyclerViewNew.adapter = adapter
//            binding.recyclerViewHot.refreshData(hots)
        }
    }

    private fun initAdapter() {
//        val layoutManager = OffsetLinearLayoutManager(requireContext(), 2)
//        binding.recyclerView.addItemDecoration(HomeItemDecoration())
//        binding.recyclerView.layoutManager = layoutManager
//        binding.recyclerView.adapter = adapter
//
//        binding.recyclerView.addOnScrollListener(onScrollListener)


    }

    private val onScrollListener = object : RecyclerView.OnScrollListener() {

        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) = Unit

        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            recyclerViewDy += dy
            changeToolbarColor(recyclerViewDy, true)
        }
    }

    override fun onResume() {
        super.onResume()
//        val scrollOffset = binding.recyclerView.computeVerticalScrollOffset()
//        changeToolbarColor(scrollOffset, true)
    }

    private fun changeToolbarColor(scrollOffset: Int, change: Boolean) {
//        val toolbarHeight = AutoSizeUtils.dp2px(context, 44f)
//        val statusBarHeight = ScreenUtils.getStatusBarHeight()
//        if (recyclerViewDy > (toolbarHeight + statusBarHeight)) {
////            (parentFragment as? HomeFragment)?.changeToolbarColor(1f, true)
//        } else {
//            val percentage = scrollOffset / (toolbarHeight + statusBarHeight).toFloat()
//            // 修改状态栏颜色
//            (parentFragment as? HomeFragment)?.changeToolbarColor(percentage, true)
//        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
//        binding.recyclerView.removeOnScrollListener(onScrollListener)
//        binding.recyclerView.adapter = null
        this@HomeGameFragment.ttNativeExpressAd?.destroy()
        this@HomeGameFragment.ttNativeExpressAd = null
        handler.removeCallbacks(runnable)
    }

    /**
     * 加载信息流广告
     */
    private fun loadFeedAD() {
        val type4ADIndex = adapter.items.indexOfFirst { entity ->
            return@indexOfFirst entity.moduleType == ITEM_TYPE4_AD
        }
        if (type4ADIndex != -1) {
            return
        }

        val mTTAdNative = TTAdSdk.getAdManager().createAdNative(activity)
        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.HOME_GAME)
            .setExpressViewAcceptedSize(360f, 240f)
            .setAdCount(1)
            .build()

        mTTAdNative.loadNativeExpressAd(adSlot, object : TTAdNative.NativeExpressAdListener {
            override fun onError(errorCode: Int, errorMessage: String?) {
                Logger.i("953864646 loadFeedAd errorCode: $errorCode errorMessage: $errorMessage")
            }

            override fun onNativeExpressAdLoad(ads: MutableList<TTNativeExpressAd>?) {
                if (ads.isNullOrEmpty()) {
                    return
                }

                val type4ADIndex = adapter.items.indexOfFirst { entity ->
                    return@indexOfFirst entity.moduleType == ITEM_TYPE4_AD
                }

                if (type4ADIndex == -1) {
                    ads.firstOrNull()?.let { ttNativeExpressAd ->
                        this@HomeGameFragment.ttNativeExpressAd = ttNativeExpressAd

                        // 找到 游戏万花筒第一个条目
                        val type4Index = adapter.items.indexOfFirst { entity ->
                            return@indexOfFirst entity.moduleType == ITEM_TYPE4
                        }

                        if (type4Index != -1) {
                            val homeEntity = HomeEntity(
                                ttNativeExpressAd = ttNativeExpressAd,
                                moduleType = HomeEntity.ITEM_TYPE4_AD
                            )
                            val adPosition = type4Index + 1
                            adapter.add(adPosition, homeEntity)
                            bindADDislike(ttNativeExpressAd, adPosition)
                        }
                    }
                }
            }
        })
    }

    /**
     * 绑定广告点击事件
     */
    private fun bindADDislike(ttNativeExpressAd: TTNativeExpressAd, adPosition: Int) {
        ttNativeExpressAd.setDislikeCallback(
            activity,
            object : TTAdDislike.DislikeInteractionCallback {
                override fun onShow() {

                }

                override fun onSelected(position: Int, value: String?, enforce: Boolean) {
                    // 用户选择不喜欢原因后，移除广告展示
                    adapter.removeAt(adPosition)
                    this@HomeGameFragment.ttNativeExpressAd?.destroy()
                    this@HomeGameFragment.ttNativeExpressAd = null
                }

                override fun onCancel() {
                }
            })
    }
}