package com.gamexigua.watermelon.control

import android.app.Application
import com.orhanobut.logger.Logger

object KaoPuSdk {
    private const val CHANNEL_ID = "694da944c50fff8fde77975854289b08"
    private const val KAO_PU_BASE_URL = "https://os.yun.kaopuyun.com:8013/"

//    private var mWhaleCloudOnSdkListener: WhaleCloud.OnSdkListener? = null
//
//    fun sdkLoading(
//        application: Application,
//        channelID: String,
//        kaoPuToken: String,
//        sn: String,
//        whaleCloudOnSdkListener: WhaleCloud.OnSdkListener
//    ) {
////        this.mWhaleCloudOnSdkListener = whaleCloudOnSdkListener
//        val logInfo = """
//                CHANNEL_ID: $CHANNEL_ID
//                KAO_PU_BASE_URL: $KAO_PU_BASE_URL
//                kaoPuToken: $kaoPuToken
//                sn: $sn
//            """.trimIndent()
//
//        Logger.i("logInfo: $logInfo")
//
////        WhaleCloud.getInstance().sdkLoading(application, channelID, KAO_PU_BASE_URL, kaoPuToken, sn, object : WhaleCloud.OnSdkListener {
////            override fun onSdkFail(errCode: Int, errMessage: String) {
////                mWhaleCloudOnSdkListener?.onSdkFail(errCode, errMessage)
////            }
////
////            override fun onSdkSucc() {
////                mWhaleCloudOnSdkListener?.onSdkSucc()
////            }
////        })
//    }

    fun removeWhaleCloudOnSdkListener() {
//        mWhaleCloudOnSdkListener = null
    }
}
