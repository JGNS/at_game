package com.gamexigua.watermelon.core.base.utils

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Base64
import android.view.ViewGroup
import androidx.databinding.library.BuildConfig
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.model.game.Archive
import com.gamexigua.watermelon.core.model.game.Archives
import com.gamexigua.watermelon.core.model.game.GameBean
import com.gamexigua.watermelon.core.model.game.SignInfo
import com.media.atkit.AnTongManager
import com.media.atkit.Constants
import com.media.atkit.beans.UserInfo
import com.media.atkit.listeners.AnTongPlayerListener
import com.media.atkit.utils.StatusCallbackUtil
import com.media.atkit.widgets.AnTongVideoView
import com.orhanobut.logger.Logger
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

/**
 * e38c58c369b36ead298515e48b29c6a8 鼠标测试
 * d542f105fce6ae7b223424d412f4bb71 手柄测试
 */
object AnTongSdk {

    var anTongVideoView: AnTongVideoView? = null
    const val SUPPLIER = "antong"
    private var mRequestDeviceSuccess: RequestDeviceSuccess? = null
    private val TAG = "AnTongSdk"

    // 3a 后台定义的
    const val TARGET = "at"

    // private const val ACCESS_KEY_ID = "DOCkFGHXZwBPTJwb"
    private const val ACCESS_KEY_ID = "yfdCTRIRqGGVdsRx"
    private const val CHANNEL_ID = "mjb"

    private var userId = ""
    private var userToken = ""
    private var gameId = ""
    private var anTongPackageName = ""
    private var archives: Archives? = null
    var gameBean: GameBean? = null

    fun initSdk(context: Context) {
        Constants.IS_DEBUG = BuildConfig.DEBUG
//        AnTongManager.getInstance().init(context, CHANNEL_ID, ACCESS_KEY_ID)
    }

    fun initAnTongVideoView(context: Context, appID: String) {
        AnTongManager.getInstance().init(context, CHANNEL_ID, appID)
        if (anTongVideoView == null) {
            anTongVideoView = AnTongVideoView(context)
        }
        anTongVideoView?.setHmcpPlayerListener(mAnTongPlayerListener)
    }

    fun playNew(
        userId: String,
        userToken: String,
        info: SignInfo,
        archivelist: List<Archive>,
        requestDeviceSuccess: RequestDeviceSuccess
    ) {
        this.mRequestDeviceSuccess = requestDeviceSuccess
        this.userId = userId
        this.userToken = userToken
        this.gameId = info.gameID
        onSignSuccessNew(info, archivelist)
    }

    fun play(
        userId: String,
        userToken: String,
        gameId: Int,
        anTongPackageName: String,
        archives: Archives?,
        requestDeviceSuccess: RequestDeviceSuccess
    ) {
//        this.mRequestDeviceSuccess = requestDeviceSuccess
//        this.userId = userId
//        this.userToken = userToken
//        this.gameId = gameId
//        this.anTongPackageName = anTongPackageName
//        this.archives = archives
//
//        checkSign(userId, userToken, anTongPackageName, "mjb")
    }

//    private fun getProtoData(userId: String, token: String, gameId: Int): String {
//        val protoJSONObject = JSONObject()
//        protoJSONObject.put("user_id", userId)
//        protoJSONObject.put("game_id", gameId)
//        protoJSONObject.put("token", token)
//        protoJSONObject.put("bid", ACCESS_KEY_ID)
//        protoJSONObject.put("platform", "android")
//        protoJSONObject.put("cid", "99999")
//        protoJSONObject.put("type", 2)
//        val toString = protoJSONObject.toString()
//        val byteArray = toString.toByteArray()
//        return Base64.encodeToString(byteArray, Base64.DEFAULT)
//    }

    fun onDestroy() {
        anTongVideoView?.onDestroy()
        val parentViewGroup = anTongVideoView?.parent as? ViewGroup
        if (parentViewGroup != null && anTongVideoView != null) {
            parentViewGroup.removeView(anTongVideoView)
        }
        anTongVideoView = null
    }

    fun removeView() {
        val parentViewGroup = anTongVideoView?.parent as? ViewGroup
        if (parentViewGroup != null && anTongVideoView != null) {
            anTongVideoView?.onDestroy()
            parentViewGroup.removeView(anTongVideoView)
        }
        anTongVideoView = null
    }

    fun leaveQueue() {
        anTongVideoView?.leaveQueue()
    }

    private val mAnTongPlayerListener = object : AnTongPlayerListener {
        override fun antongPlayerStatusCallback(callback: String?) {
            if (TextUtils.isEmpty(callback)) {
                return
            }
            val jsonObject = JSONObject(callback)
            val status = jsonObject.getInt(StatusCallbackUtil.STATUS)
            when (status) {
                Constants.STATUS_FIRST_FRAME_ARRIVAL -> {
                    anTongVideoView?.setHmcpPlayerListener(null)
                    // 跳转远程页面
                    mRequestDeviceSuccess?.onRequestDeviceSuccess()
                    mRequestDeviceSuccess = null
                }

                Constants.STATUS_NOT_FOND_GAME -> {
                    val hasData = jsonObject.has("data")
                    if (hasData) {
                        val data = jsonObject.optString("data")
                        mRequestDeviceSuccess?.onRequestDeviceFailed(data)
                    } else {
                        mRequestDeviceSuccess?.onRequestDeviceFailed("未获取到相应游戏")
                    }
                }

                Constants.STATUS_SIGN_FAILED -> {
                    val hasData = jsonObject.has("data")
                    if (hasData) {
                        val data = jsonObject.optString("data")
                        mRequestDeviceSuccess?.onRequestDeviceFailed(data)
                    } else {
                        mRequestDeviceSuccess?.onRequestDeviceFailed("验签失败")
                    }
                }
            }
        }

        override fun onPlayerError(errorCode: Int, errorMsg: String) {
            if (mRequestDeviceSuccess != null) {
                mRequestDeviceSuccess?.onRequestDeviceFailed(errorMsg)
            }
        }
    }

//    private fun checkSign(userId: String, userToken: String, packageName: String, accessChannel: String) {
//        val json = JSONObject().apply {
//            put("userID", userId)
//            put("userToken", userToken)
//            put("packageName", packageName)
//            put("accessChannel", accessChannel)
//        }.toString()
//        val requestBody = json.toRequestBody("application/json".toMediaType())
//        val request = Request.Builder()
//            .url("${AppConstant.HTTP_URL}/api/v1/cloud_pc/app/check_sign")
//            .post(requestBody)
//            .addHeader("token", userToken)
//            .build()
//        val call = OkHttpClient().newCall(request)
//        call.enqueue(object : Callback {
//            override fun onFailure(call: Call, e: IOException) {
//                e.printStackTrace()
//                onSignFailure(e.message)
//            }
//
//            override fun onResponse(call: Call, response: Response) {
//                val body = response.body?.string()
//                if (!TextUtils.isEmpty(body)) {
//                    kotlin.runCatching {
//                        JSONObject(body!!).getJSONObject("data").getString("sign")
//                    }.onSuccess { sign ->
//                        // 切换到主线程处理成功的回调
//                        Handler(Looper.getMainLooper()).post {
//                            onSignSuccess(sign)
//                        }
//                    }.onFailure { e ->
//                        onSignFailure(e.message)
//                    }
//                }
//            }
//        })
//    }

    fun onSignSuccessNew(sign: SignInfo, archivelist: List<Archive>) {
        //SignInfo(appID=nZUlUkleYzTwtqCJ, appendValue=null, businessGameId=8a494ebc6805feee164662c14036e5e0, clientType=2,gameID=79571b396a00cf05e7a49e3e41880905,
        // protoData=cg0eQlXhl6okIqEuzflUsg43vzDmvH4DKf3MMFygmTmFK7+G0gjVYQ1ec8itwl/sZV47dgMoT+H6XFm4xIMNhZXbBGbKGXW3IrGhkwR/FciKVRX0scJL59AMdwJESITQdSbZ1cIQuY0/pLdPtYdrbA==,
        // sign=20a6becb4afd1db37dd15567637830a3, signType=at, timeStamp=1760582671069,
        // userInfo={"userID":"u075efff0bf3a9f9","flag":1})
        // 判断是否是秒进
        val userInfoStr = JSONObject(sign.userInfo)
//        val hasFastPlay = UserManager.getUserInfo()?.hasFastPlay() ?: false
//        val flag = if (hasFastPlay) {
//            48
//        } else {
//            1
//        }
        val userInfo = UserInfo()
        userInfo.userId = userInfoStr.getString("userID")
//        userInfo.userToken = userToken
        userInfo.flag = userInfoStr.getInt("flag")
        anTongVideoView?.setUserInfo(userInfo)

        val bundle = Bundle()
        bundle.putInt(AnTongVideoView.PLAY_TIME, 99999)
        bundle.putInt(AnTongVideoView.VIEW_RESOLUTION_WIDTH, 1920)
        bundle.putInt(AnTongVideoView.VIEW_RESOLUTION_HEIGHT, 1080)
        bundle.putBoolean(AnTongVideoView.IS_ARCHIVE, false)
        bundle.putString(AnTongVideoView.PROTO_DATA, sign.protoData)
        bundle.putBoolean(AnTongVideoView.AUTO_PLAY_AUDIO, true)

        // 业务方游戏id，必填 调用方的游戏ID，用于存档用于游戏关系映射到安通
        bundle.putString(AnTongVideoView.BUSINESS_GAME_ID, sign.businessGameId)
        bundle.putInt(AnTongVideoView.RESOLUTION_ID, 4)
        bundle.putString(AnTongVideoView.EXTRA_ID, "")
        bundle.putString(AnTongVideoView.PIN_CODE, "")
        bundle.putString(AnTongVideoView.PLAY_TOKEN, "")
        bundle.putString(AnTongVideoView.APP_CHANNEL, "mjb")
        bundle.putBoolean(AnTongVideoView.IS_PORTRAIT, false)
        bundle.putString(AnTongVideoView.SIGN, sign.sign)
        bundle.putInt(AnTongVideoView.NO_INPUT_TIMEOUT, 5 * 60)
        bundle.putString(AnTongVideoView.PKG_NAME, sign.gameID)
        bundle.putString("signType", "at")
        bundle.putLong("timestamp", sign.timeStamp.toLong())
        val richDataBundle = richDataBundle(archivelist)
        // 添加 richData，主要是附带的存档数据
        bundle.putBundle(AnTongVideoView.RICH_DATA, richDataBundle)
        Logger.i("gameDetail: bundle:$bundle")
        //Bundle[{playToken=, richData=Bundle[{specificArchive=Bundle[{gameId=79571b396a00cf05e7a49e3e41880905, thirdParty=false, uploadArchive=true}]}],
        // isArchive=false, extraId=, viewResolutionHeight=1080,
        // protoData=rwCa21V0mKe9s0Z2ecQ5paUCxtd0vdsRCHy+badCyC5j03oHeY+VaEvU2bG3u7crJY/79JJTo6sByt29AUz6tpQ/iIEYbxnIBzyLh4OMXU15jEAtHZo/4p6eTSDGgoeVToW/hXAm3oVJtEeVEYSEyw==,
        // pinCode=, pkgName=79571b396a00cf05e7a49e3e41880905, playingtime=99999, isPortrait=false, resolutionId=4, sign=940815368bfa8a4a18a927f178eab026,
        // autoPlayAudio=true, businessGameId=8a494ebc6805feee164662c14036e5e0, viewResolutionWidth=1920, noInputTimeout=300, appChannel=mjb}]
        anTongVideoView?.play(bundle)
    }

    fun onSignSuccess(sign: String) {
//        // 判断是否是秒进
//        val hasFastPlay = UserManager.getUserInfo()?.hasFastPlay() ?: false
//        val flag = if (hasFastPlay) {
//            48
//        } else {
//            1
//        }
//        val userInfo = UserInfo()
//        userInfo.userId = userId
//        userInfo.userToken = userToken
//        userInfo.flag = flag
//        anTongVideoView?.setUserInfo(userInfo)
//
//        val bundle = Bundle()
//        bundle.putInt(AnTongVideoView.PLAY_TIME, 99999)
//        bundle.putInt(AnTongVideoView.VIEW_RESOLUTION_WIDTH, 1920)
//        bundle.putInt(AnTongVideoView.VIEW_RESOLUTION_HEIGHT, 1080)
//        bundle.putBoolean(AnTongVideoView.IS_ARCHIVE, false)
//
//        val protoData = getProtoData(userId, userToken, gameId)
//        bundle.putString(AnTongVideoView.PROTO_DATA, protoData)
//
//        bundle.putBoolean(AnTongVideoView.AUTO_PLAY_AUDIO, true)
//
//        // 业务方游戏id，必填 调用方的游戏ID，用于存档用于游戏关系映射到安通
//        bundle.putString(AnTongVideoView.BUSINESS_GAME_ID, gameId.toString())
//        bundle.putInt(AnTongVideoView.RESOLUTION_ID, 4)
//        bundle.putString(AnTongVideoView.EXTRA_ID, "")
//        bundle.putString(AnTongVideoView.PIN_CODE, "")
//        bundle.putString(AnTongVideoView.PLAY_TOKEN, "")
//        bundle.putString(AnTongVideoView.APP_CHANNEL, "mjb")
//        bundle.putBoolean(AnTongVideoView.IS_PORTRAIT, false)
//        bundle.putString(AnTongVideoView.SIGN, sign)
//        bundle.putInt(AnTongVideoView.NO_INPUT_TIMEOUT, 5 * 60)
//        bundle.putString(AnTongVideoView.PKG_NAME, anTongPackageName)
//        val richDataBundle = richDataBundle()
//        // 添加 richData，主要是附带的存档数据
//        bundle.putBundle(AnTongVideoView.RICH_DATA, richDataBundle)
//        anTongVideoView?.play(bundle)
    }

    private fun richDataBundle(archivelist: List<Archive>): Bundle {
        val richDataBundle = Bundle()
        val specificArchiveBundle = Bundle()
        specificArchiveBundle.putString("gameId", gameId.toString())
        specificArchiveBundle.putBoolean("uploadArchive", true)
        var archives = archivelist.firstOrNull()
        if (archives == null) {
            specificArchiveBundle.putBoolean("thirdParty", false)
        } else {
            specificArchiveBundle.putBoolean("thirdParty", true)
            kotlin.runCatching {
                archives!!.cid.toInt()
            }.onSuccess { cid ->
                specificArchiveBundle.putInt("cid", cid)
            }.onFailure {
                specificArchiveBundle.putInt("cid", 0)
            }
            specificArchiveBundle.putString("downloadUrl", archives!!.downLoadUrl)
            specificArchiveBundle.putString("md5", archives!!.fileMD5)
            specificArchiveBundle.putString("format", archives!!.format)
        }
        richDataBundle.putBundle("specificArchive", specificArchiveBundle)
        return richDataBundle
    }

    fun onSignFailure(errorInfo: String?) {
        mRequestDeviceSuccess?.onRequestDeviceFailed(errorInfo ?: "获取签名异常")
    }
}