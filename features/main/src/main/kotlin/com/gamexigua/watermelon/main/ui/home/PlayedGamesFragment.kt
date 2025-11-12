package com.gamexigua.watermelon.main.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.main.databinding.FragmentPlayedGamesBinding
import com.gamexigua.watermelon.main.ui.home.adapter.PlayedGamesAdapter
import com.gamexigua.watermelon.main.ui.mine.decoration.GridDividerItemDecoration
import com.gamexigua.watermelon.main.ui.mine.viewmodel.MineFragmentViewModel
import com.hjq.toast.Toaster
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 玩过tab页面
 */
@AndroidEntryPoint
class PlayedGamesFragment : BaseBindingFragment<FragmentPlayedGamesBinding>() {

    private val viewModel by viewModels<MineFragmentViewModel>()
    private lateinit var playedGamesAdapter: PlayedGamesAdapter
    private var loadDataJob: Job? = null

    override fun initView(view: View, savedInstanceState: Bundle?) {
        initRecyclerView()
    }

    override fun initData() {
        // initData中不加载数据，在onResume中加载
    }

    override fun onResume() {
        super.onResume()
        // 每次onResume时都重新刷新数据
        refreshData()
    }

    private fun initRecyclerView() {
        // 使用网格布局，每行3列
        val layoutManager = GridLayoutManager(requireContext(), 3, GridLayoutManager.VERTICAL, false)
        binding.recyclerViewPlayedGames.layoutManager = layoutManager
        binding.recyclerViewPlayedGames.setHasFixedSize(true)
        
        playedGamesAdapter = PlayedGamesAdapter()
        binding.recyclerViewPlayedGames.adapter = playedGamesAdapter
        
        // 添加网格分割线
        val spacing = SizeUtils.dp2Px(requireContext(), 8f)
        binding.recyclerViewPlayedGames.addItemDecoration(
            GridDividerItemDecoration(3, spacing)
        )
    }

    /**
     * 刷新数据，每次调用都会重新请求网络
     */
    private fun refreshData() {
        // 取消之前的请求
        loadDataJob?.cancel()
        
        // 启动新的请求
        loadDataJob = lifecycleScope.launch {
            viewModel.getGameOftenList(onError = { e ->
                Toaster.show(e)
            }).collect { list ->
                if (list.isNotEmpty()) {
                    playedGamesAdapter.submitList(list)
                } else {
                    playedGamesAdapter.submitList(emptyList())
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // 取消正在进行的请求
        loadDataJob?.cancel()
        loadDataJob = null
        binding.recyclerViewPlayedGames.adapter = null
    }

    companion object {
        fun newInstance(): PlayedGamesFragment {
            return PlayedGamesFragment()
        }
    }
}

