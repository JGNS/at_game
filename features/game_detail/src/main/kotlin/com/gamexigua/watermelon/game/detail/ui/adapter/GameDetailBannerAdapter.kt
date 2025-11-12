package com.gamexigua.watermelon.detail.ui.adapter

import android.widget.FrameLayout
import android.widget.ImageView
import coil.dispose
import coil.load
import coil.transform.RoundedCornersTransformation
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.core.model.LogoDetail2
import com.gamexigua.watermelon.detail.R
import com.zhpan.bannerview.BaseBannerAdapter
import com.zhpan.bannerview.BaseViewHolder

class GameDetailBannerAdapter : BaseBannerAdapter<Any>() {

    private val TYPE_LOGO_DETAIL = 1
    private val TYPE_EXPRESS_AD = 2

    override fun bindData(holder: BaseViewHolder<Any>?, data: Any?, position: Int, pageSize: Int) {
        val itemViewType = getItemViewType(position)
        if (itemViewType == TYPE_LOGO_DETAIL && data is LogoDetail2) {
            val imageView = holder?.findViewById<ImageView>(R.id.image_view)
            imageView?.load(data.url) {
                val radius = SizeUtils.dp2Px(imageView.context, 11)
                transformations(RoundedCornersTransformation(radius.toFloat()))
            }
        } else if (itemViewType == TYPE_EXPRESS_AD && data is TTNativeExpressAd) {
            val adLayout = holder?.findViewById<FrameLayout>(R.id.iv_listitem_express)
            val expressAdView = data.expressAdView


            if (expressAdView != null) {
                adLayout?.removeAllViews()
                if (expressAdView.parent == null) {
                    adLayout?.addView(expressAdView)
                }
            }
        }
    }

    override fun getLayoutId(viewType: Int): Int {
        if (viewType == TYPE_LOGO_DETAIL) {
            return R.layout.item_detail_banner
        } else if (viewType == TYPE_EXPRESS_AD) {
            return R.layout.listitem_ad_native_express
        }

        return R.layout.item_detail_banner
    }

    override fun onViewRecycled(holder: BaseViewHolder<Any>) {
        val imageView = holder.findViewById<ImageView>(R.id.image_view)
        imageView?.dispose()
    }

    override fun getViewType(position: Int): Int {
        val data = mList[position]

        if (data is LogoDetail2) {
            return TYPE_LOGO_DETAIL
        } else if (data is TTNativeExpressAd) {
            return TYPE_EXPRESS_AD
        }

        return super.getViewType(position)
    }
}
