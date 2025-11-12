package com.gamexigua.watermelon.main.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.main.databinding.ItemHome4AdBinding
import com.orhanobut.logger.Logger

class Item4AD : BaseMultiItemAdapter.OnMultiItemAdapterListener<HomeEntity, Item4AD.VH> {

    class VH(val binding: ItemHome4AdBinding) : RecyclerView.ViewHolder(binding.root) {
    }

    override fun onBind(holder: VH, position: Int, item: HomeEntity?) {
        val expressContainer = holder.binding.expressContainer

        item?.ttNativeExpressAd?.let { ttNativeExpressAd ->
            bindAdListener(ttNativeExpressAd, expressContainer)
        }
    }

    override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): VH {
        val viewBinding = ItemHome4AdBinding.inflate(LayoutInflater.from(context), parent, false)
        return VH(viewBinding)
    }


    private fun bindAdListener(ttNativeExpressAd: TTNativeExpressAd, expressContainer: FrameLayout) {
        ttNativeExpressAd.setExpressInteractionListener(object : TTNativeExpressAd.ExpressAdInteractionListener {
            override fun onAdClicked(view: View?, type: Int) {
            }

            override fun onAdShow(view: View?, type: Int) {
            }

            override fun onRenderFail(view: View?, errorMessage: String?, errorCode: Int) {
                Logger.i("Item4AD errorMessage: $errorMessage errorCode: $errorCode")
            }

            override fun onRenderSuccess(view: View, width: Float, height: Float) {
                expressContainer.removeAllViews()
                expressContainer.addView(view)
            }
        })

        ttNativeExpressAd.render()
    }

    override fun isFullSpanItem(itemType: Int): Boolean {
        return true
    }
}