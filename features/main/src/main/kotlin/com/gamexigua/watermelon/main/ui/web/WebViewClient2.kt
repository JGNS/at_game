package com.gamexigua.watermelon.main.ui.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import com.just.agentweb.WebViewClient

class WebViewClient2(val mContext: Context?) : WebViewClient() {

    private val QQ_SCHEME = "mqqopensdkapi://"

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        val url = request.url.toString()

        // QQ
        if (url.startsWith(QQ_SCHEME)) {
            startActivity(url)
            return true
        }

        return super.shouldOverrideUrlLoading(view, request)
    }

    private fun startActivity(url: String) {
        mContext ?: return

        val intent = Intent()
        intent.setAction(Intent.ACTION_VIEW)
        intent.setData(Uri.parse(url))
        mContext.startActivity(intent)
    }
}