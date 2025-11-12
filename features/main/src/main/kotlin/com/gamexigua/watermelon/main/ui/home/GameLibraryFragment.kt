package com.gamexigua.watermelon.main.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.chad.library.adapter.base.QuickAdapterHelper
import com.chad.library.adapter.base.loadState.LoadState
import com.chad.library.adapter.base.loadState.trailing.TrailingLoadStateAdapter
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.main.databinding.FragmentLibraryBinding
import com.gamexigua.watermelon.main.ui.adapter.GameLibraryItemAdapter
import com.gamexigua.watermelon.main.ui.adapter.GameLibraryTypeAdapter
import com.gamexigua.watermelon.main.viewmodel.GameLibraryViewModel
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * 游戏库
 */
@AndroidEntryPoint
class GameLibraryFragment : BaseBindingFragment<FragmentLibraryBinding>() {

    private val viewModel by viewModels<GameLibraryViewModel>()
    private lateinit var gameTypeAdapter: GameLibraryTypeAdapter
    private lateinit var libraryGameAdapter: GameLibraryItemAdapter
    private lateinit var libraryGameHelper: QuickAdapterHelper

    override fun initView(view: View, savedInstanceState: Bundle?) {
        initGameTypeRecyclerView()
        initGameRecyclerView()

        // 获取数据
        lifecycleScope.launch {
            viewModel.getGameTypes { errorInfo ->
                Logger.i(errorInfo)
            }.collect { gameTypeList ->
                gameTypeAdapter.submitList(gameTypeList)
                gameTypeList.firstNotNullOf { firstGameType ->
                    searchGameForType(firstGameType)
                }
            }
        }
    }

    // 页面左边的游戏分类条目
    private fun initGameTypeRecyclerView() {
        gameTypeAdapter = GameLibraryTypeAdapter()

        gameTypeAdapter.setOnItemClickListener { _, _, position ->
            val result = gameTypeAdapter.setSelectIndex(position)
            if (result) {
                // 加载游戏
                gameTypeAdapter.getItem(position)?.let { gameType ->
                    searchGameForType(gameType)
                }
            }
        }

        binding.recyclerViewLeft.layoutManager = LinearLayoutManager(activity)
        binding.recyclerViewLeft.adapter = gameTypeAdapter
    }

    // 页面右边的游戏详情条目
    private fun initGameRecyclerView() {
        libraryGameAdapter = GameLibraryItemAdapter()

        libraryGameAdapter.setOnItemClickListener { _, _, position ->
            libraryGameAdapter.getItem(position)?.let { gameInfo ->
                Logger.i("gameDetail 点击的item= ${gameInfo}")
                gameInfo.gameID.let { it ->
                    GameDetailServiceProvider.toGameDetail(requireContext(), it)
                }
            }
        }

        // 加载更多
        libraryGameHelper = QuickAdapterHelper.Builder(libraryGameAdapter)
            .setTrailingLoadStateAdapter(object : TrailingLoadStateAdapter.OnTrailingListener {
                override fun onFailRetry() {
                    val pageCount = viewModel.getRetryPageCount()
                    loadMoreSearchGame(pageCount)
                }

                override fun onLoad() {
                    loadMoreSearchGame()
                }
            })
            .build()

        binding.recyclerViewRight.layoutManager = LinearLayoutManager(activity)
        binding.recyclerViewRight.adapter = libraryGameHelper.adapter
    }

    private fun searchGameForType(type: String) {
        // 加载新的游戏之前, 先把旧的清空掉
        libraryGameAdapter.submitList(emptyList())
        libraryGameHelper.trailingLoadState = LoadState.None

        lifecycleScope.launch {
            viewModel.searchGameForType(type, "", { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    libraryGameHelper.trailingLoadState = LoadState.Error(Throwable(errorInfo))
                }
            }).collect { gameList -> //
                libraryGameAdapter.submitList(gameList)
                libraryGameHelper.trailingLoadState = LoadState.NotLoading(gameList.size != 10)
            }
        }
    }

    private fun loadMoreSearchGame(retryPageCount: Int = -1) {
        lifecycleScope.launch {
            viewModel.loadMoreSearchGame(retryPageCount = retryPageCount) { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    libraryGameHelper.trailingLoadState = LoadState.Error(Throwable(errorInfo))
                }
            }.collectLatest { gameList ->
                if (gameList.isNotEmpty()) {
                    libraryGameAdapter.addAll(gameList)
                }
                libraryGameHelper.trailingLoadState = LoadState.NotLoading(gameList.size != 10)
            }
        }
    }

    companion object {
        fun newInstance(): GameLibraryFragment {
            return GameLibraryFragment()
        }
    }
}