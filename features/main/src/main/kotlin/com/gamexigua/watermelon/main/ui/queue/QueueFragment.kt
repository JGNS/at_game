package com.gamexigua.watermelon.main.ui.queue

import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import com.blankj.utilcode.util.ClickUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdLoadType
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.bytedance.sdk.openadsdk.TTRewardVideoAd
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.iml.RewardAdInteractionListener
import com.gamexigua.watermelon.core.base.iml.RewardVideoAdListener
import com.gamexigua.watermelon.core.base.iml.TTAdDislikeListener
import com.gamexigua.watermelon.core.base.iml.TTNativeExpressListener
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.base.utils.hasFastPlay
import com.gamexigua.watermelon.core.common.constant.PayEntranceType
import com.gamexigua.watermelon.core.common.constant.TTAdSdkConfig
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.IDispatchServiceProvider
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.core.data.websocket.dispatch.REASON_EXIT_QUEUE
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.databinding.DialogQueueBinding
import com.gamexigua.watermelon.main.ui.dialog.QueueQuitStayDialog
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject

@AndroidEntryPoint
class QueueFragment : BaseBindingFragment<DialogQueueBinding>() {

    private var dialogListener: DialogListener? = null
    private val viewModel by viewModels<QueueViewModel>()
    private var dispatchQueueInfo: DispatchQueueInfo? = null

    private var mTTAdNative: TTAdNative? = null
    private var mTTBannerAd: TTNativeExpressAd? = null
    private var isRewardValid = false

    // 广告加速
    private var adAccelerationNumber = 0

    private var queueQuitStayDialog: QueueQuitStayDialog? = null

    // 用户点击了广告排队当时的状态
    var adAccelerationState = 0

    override fun initView(view: View, savedInstanceState: Bundle?) {
        binding.btnExit.setOnClickListener {
            showQueueQuitStayDialog()
        }

        val dispatchQueueInfo = arguments?.getParcelable<DispatchQueueInfo>(EXTRA_QUEUE_INFO)

        updateQueueData(dispatchQueueInfo)

        startRotateAnimation(5000)
        binding.btnFloat.visibility = View.GONE

        // 不是免费时长渠道包的情况下，再去获取秒进广告位
//        if (!Channel.getDefault().isFreeTimeChannel) {
//            // 获取秒进广告位的信息
//            viewModel.getFastQueueAdvertisingSpaceState()
//        }

        viewModel.getFastQueueAdvertisingSpaceState()

        ClickUtils.applyGlobalDebouncing(binding.layoutFastPlay, 200) {
            if (Channel.getDefault().isFreeTimeChannel) {
                viewModel.useDurationFastPlay()
            } else {
                clickFastQueue()
            }
        }

        // 不是华为渠道的情况下, 去除广告加速按钮
        if (!Channel.getDefault().closeAD()) {
            // 广告加速按钮
            ClickUtils.applyGlobalDebouncing(binding.btnAdAcceleration, 200) {
                adAcceleration()
            }
            binding.btnAdAcceleration.visibility = View.VISIBLE
        } else {
            binding.btnAdAcceleration.visibility = View.GONE
        }

        initTTSDKConfig()
        setTitle();
        viewModel.refreshState.observe(viewLifecycleOwner) {
            IDispatchServiceProvider.retryDispatch()
            // 重新更新一下title
            setTitle();
        }
    }

    private fun setTitle() {
        val hasFastPlay = UserManager.getUserInfo()?.hasFastPlay() ?: false
        if (hasFastPlay) {
            binding.tvTitle.text = "秒进队列"
            binding.tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        } else {
            binding.tvTitle.text = "普通队列"
            binding.tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        }
    }

    fun updateQueueData(dispatchQueueInfo: DispatchQueueInfo?) {
        val currentState = lifecycle.currentState
        if (dispatchQueueInfo != null && currentState != Lifecycle.State.INITIALIZED && currentState != Lifecycle.State.DESTROYED) {
            this.dispatchQueueInfo = dispatchQueueInfo

            /**
             * 如果当前在排队的名次大于看广告加速的, 则跳过广告加速的名次
             * 比如排队第8名, 加速2名,则实际显示 第六名
             */
            val waitNum = dispatchQueueInfo.waitNum

            if (waitNum - adAccelerationNumber <= 0) {
                binding.tvQueueWaitNum.text = "1"
            } else {
                binding.tvQueueWaitNum.text = (waitNum - adAccelerationNumber).toString()
            }

            binding.tvQueueTotalNum.text = requireContext().getString(R.string.queue_total_num, dispatchQueueInfo.totalNum)

            val waitFastQueueNum = dispatchQueueInfo.waitFastQueueNum
            binding.tvFastQueueCount.text = "${waitFastQueueNum}人排队中"
        }
    }

    private fun startRotateAnimation(duration: Long) {
        val rotateAnimation = RotateAnimation(
            0f,
            359f,
            Animation.RELATIVE_TO_SELF,
            0.5f,
            Animation.RELATIVE_TO_SELF,
            0.5f
        )
        val lin = LinearInterpolator()
        rotateAnimation.interpolator = lin
        // 设置动画持续周期
        rotateAnimation.duration = duration
        // 设置重复次数
        rotateAnimation.repeatCount = Animation.INFINITE
        // 动画执行完后是否停留在执行完的状态
        rotateAnimation.fillAfter = true

        binding.ivQueueCenterNormalQueue2.animation = rotateAnimation
    }

    private fun stopRotateAnimation() {
        binding.ivQueueCenterNormalQueue2.animation?.cancel()
    }

    private fun initTTSDKConfig() {
        if (Channel.getDefault().closeAD()) {
            return
        }

        binding.expressContainer.removeAllViews()
        // 获取屏幕宽度的dp值
        val adWidth = px2dp(resources.displayMetrics.widthPixels.toFloat())
        val adHeight = adWidth * (130f / 300f)
        mTTAdNative = TTAdSdk.getAdManager().createAdNative(requireContext())
        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.SEARCH)
            .setAdCount(1)
            .setExpressViewAcceptedSize(adWidth.toFloat(), adHeight)
            .build()
        mTTAdNative?.loadBannerExpressAd(adSlot, object : TTAdNative.NativeExpressAdListener {
            override fun onError(code: Int, message: String?) {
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

        ad.setDislikeCallback(activity, object : TTAdDislikeListener() {
            override fun onSelected(position: Int, value: String?, enforce: Boolean) {
                binding.expressContainer.removeAllViews()
            }
        })
    }

    /**
     * 激励视频广告加速
     */
    private fun adAcceleration() {
        (activity as? BaseActivity<*>)?.showLoading()
        // 冻结排队

        // 检查当前是否属于调度排队还是海马云排队
        val checkDisPatchConnect = viewModel.checkDisPatchConnect()
        if (checkDisPatchConnect) {
            viewModel.sendFrozenQueueStatus(true)
            adAccelerationState = 1
        } else {
            HmcpSdk.onDestroy()
            adAccelerationState = 2
        }

        // 获取激励视频
        //step5:创建广告请求参数AdSlot
        val adSlot = AdSlot.Builder()
            .setCodeId(TTAdSdkConfig.REWARD_QUEUE_ACCELERATION) // 广告代码位Id
            .setAdLoadType(TTAdLoadType.LOAD)
            .build()

        mTTAdNative?.loadRewardVideoAd(adSlot, object : RewardVideoAdListener() {
            override fun onError(code: Int, message: String) {
                Logger.i("loadRewardVideoAd code: $code message: $message")
                Toaster.show("广告获取失败,加速失败")
                (activity as? BaseActivity<*>)?.dismissLoading()

                if (adAccelerationState == 1) {
                    viewModel.sendFrozenQueueStatus(false)
                } else if (adAccelerationState == 2) {
                    IDispatchServiceProvider.reconnectDispatch()
                }

                adAccelerationState = 0
            }

            override fun onRewardVideoCached(ad: TTRewardVideoAd?) {
                ad?.let {
                    handleRewardAd(it)
                    it.showRewardVideoAd(activity)
                }
            }
        })
    }

    private fun handleRewardAd(ad: TTRewardVideoAd) {
        ad.setRewardAdInteractionListener(object : RewardAdInteractionListener() {
            override fun onAdShow() {
                isRewardValid = false
                (activity as? BaseActivity<*>)?.dismissLoading()
            }

            override fun onRewardArrived(isRewardValid: Boolean, rewardType: Int, extraInfo: Bundle?) {
                Logger.d("onRewardArrived isRewardValid: $isRewardValid")
                this@QueueFragment.isRewardValid = isRewardValid
            }

            override fun onAdClose() {
                val random = (2..5).random()
                adAccelerationNumber += random
                val currentWaitNum = dispatchQueueInfo?.waitNum ?: 0
                if (currentWaitNum - adAccelerationNumber >= 0) {
                    Toaster.show("广告加速成功, 前进${random}名")
                } else {
                    Toaster.show("广告加速成功")
                }

                if (adAccelerationState == 1) {
                    viewModel.sendFrozenQueueStatus(false)
                    // 再请求一下排队的信息
                    viewModel.sendOntrialEvent()
                } else if (adAccelerationState == 2) {
                    IDispatchServiceProvider.reconnectDispatch()
                }

                adAccelerationState = 0
            }
        })
    }

    override fun onDestroyView() {
        queueQuitStayDialog?.let { dialog ->
            if (dialog.isShow) {
                dialog.dismiss()
            }
        }

        // 退出排队的时候，如果有弹窗，需要关闭弹窗
        MainServiceProvider.dismissPayWebBottomDialog()

        stopRotateAnimation()
        super.onDestroyView()
        this.dialogListener = null
        mTTBannerAd?.destroy()
        mTTBannerAd = null
        mTTAdNative = null
    }

    companion object {

        const val EXTRA_QUEUE_INFO = "queue_info"

        fun newInstance(dispatchQueueInfo: DispatchQueueInfo?): QueueFragment {
            val queueFragment = QueueFragment()
            val args = Bundle()
            args.putParcelable(EXTRA_QUEUE_INFO, dispatchQueueInfo)
            queueFragment.arguments = args
            return queueFragment
        }
    }

    interface DialogListener {
        fun dismissWith(in1: () -> Unit)
    }

    fun setDialogListener(mDialogListener: DialogListener) {
        this.dialogListener = mDialogListener
    }

    private fun showQueueQuitStayDialog() {
        queueQuitStayDialog = QueueQuitStayDialog.show(requireContext())
        queueQuitStayDialog?.setButtonClickListener({
            dialogListener?.dismissWith {
                IDispatchServiceProvider.exitDispatch(REASON_EXIT_QUEUE)
                AnTongSdk.leaveQueue()
                HmcpSdk.onDestroy()
                // 刷新一下用户信息
                viewModel.refreshUserInfo(refresh = true)
            }
        }, {
            // 点击了排队等待弹窗 其实就相当于点击了秒进队列item一样
            clickFastQueue()
        })
    }

    private fun clickFastQueue() {
        // 重新发起调度请求
        // 更新一下用户信息，更新完之后，再重连
        val fastQueueAdvertisingSpace = viewModel.fastQueueAdvertisingSpace
        fastQueueAdvertisingSpace?.let { fastPlayPayEntranceAppBean ->
            when (fastPlayPayEntranceAppBean.payKind) {
                PayEntranceType.WEB -> {
                    this.dialogListener?.dismissWith {
                        IDispatchServiceProvider.exitDispatch()
                        // 断开当前的海马云链接
                        HmcpSdk.onDestroy()

                        // 断开当前的排队状态
                        toWebPage(fastPlayPayEntranceAppBean)
                    }
                }

                PayEntranceType.PRODUCT, PayEntranceType.ITEM_CARD -> {
                    activity?.let { context ->
                        MainServiceProvider.showPayWebBottomDialog(context, fastPlayPayEntranceAppBean,
                            dismiss = {

                            }, buySuccess = {
//                                viewModel.useFastQueueProp()
                                // 使用完秒进卡，再次请求一下队列信息
//                                viewModel.sendOntrialEvent()

                                // 使用完秒进卡，直接重新请求下调度吧
                                viewModel.refreshUserInfo()

                            }, infoCallback = { info ->
                                // 判断是使用秒进卡的命令
                                val jsonObject = JSONObject(info)
                                if (jsonObject.optString("cmd") == "use_card") {
//                                    viewModel.useFastQueueProp()
//                                    // 使用完秒进卡，再次请求一下队列信息
//                                    viewModel.sendOntrialEvent()
                                    viewModel.refreshUserInfo()
                                }
                            })
                    }
                }

                else -> {
                    this.dialogListener?.dismissWith {
                        IDispatchServiceProvider.exitDispatch()
                        HmcpSdk.onDestroy()

                        // 断开当前的排队状态
                        toWebPage(fastPlayPayEntranceAppBean)
                    }
                }
            }
        }
    }
}