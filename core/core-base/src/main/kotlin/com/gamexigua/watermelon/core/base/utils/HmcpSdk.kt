package com.gamexigua.watermelon.core.base.utils

import android.content.Context
import android.os.Bundle
import android.util.Base64
import android.view.ViewGroup
import com.gamexigua.watermelon.core.model.game.Archives
import com.gamexigua.watermelon.core.model.game.SpecificArchive
import com.haima.hmcp.Constants
import com.haima.hmcp.HmcpManager
import com.haima.hmcp.beans.SerializableMap
import com.haima.hmcp.beans.UserInfo
import com.haima.hmcp.enums.CloudPlayerKeyboardStatus
import com.haima.hmcp.enums.ErrorType
import com.haima.hmcp.enums.NetWorkState
import com.haima.hmcp.enums.ScreenOrientation
import com.haima.hmcp.listeners.HmcpPlayerListener
import com.haima.hmcp.listeners.OnInitCallBackListener
import com.haima.hmcp.utils.CryptoUtils
import com.haima.hmcp.utils.StatusCallbackUtil
import com.haima.hmcp.widgets.HmcpVideoView
import com.orhanobut.logger.Logger
import org.json.JSONObject
import java.io.Serializable
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 说明：
 *     1、联调期间不要使用正式 BID，测试 BID 的 GTAV 供联调使用。
 *     2、联调开始前请水哥提供回调地址。
 *     3、联调bid：697225a0599（麟可-x86-A-测试） 会调用 840 机房 3路资源，联调结束后归还。
 *     4、预计4月19日下午可完成新BID相应配置。
 *
 * 深圳麟可-x86-A-正式
 * BID：2feb92119f6
 * ApiToken：eb0e1ee0f02d1017bfe2451f534575b6
 * Appchannel：linkeA
 * accessKey：80659b43c145847c37bb84d19710809a
 * packageName：GTAV
 *
 * 麟可-x86-A-测试
 * BID：697225a0599
 * ApiToken：106d51724e9e039117b2362b02935e27
 * Appchannel：linkeA
 * accessKey：5130ab3ce7d31897222d017e4649e256
 * packageName：GTAV
 *
 *
 *
 *
 *
 * {
 *               'accessKey': '44ed8c51ba7eb8e1a08761543ad90b5f',
 *               'accessKeyId': '615a1227dc8',
 *               'gamePkName': 'GTAV',
 *               'gameName': '洛圣都5',
 *               'gameId': '123456',
 *               'channelName': 'szlk',
 *               'userId': '65d7ff1a09664cbba0722de6',
 *               'playTime': 1000000,
 *               'userToken': '65d7ff1a09664cbba0722de6',
 *               'priority': 48,
 *             }
 */
object HmcpSdk {

    const val TAG_RETRY_CONNECT = "tag_retry_connect"

    const val BID = "2feb92119f6"
    const val APP_CHANNEL = "linkeA"
    private const val ACCESS_KEY = "80659b43c145847c37bb84d19710809a"

//    const val BID = "f0828342a66"
//    const val APP_CHANNEL = "01"
//    private const val ACCESS_KEY = "d3408226873fc118ac014394a3c654cf"

    const val SUPPLIER = "haima"

    // 3a 后台定义的
    const val TARGET = "hm"

    var hmcpVideoVIew: HmcpVideoView? = null
    var mRequestDeviceSuccess: RequestDeviceSuccess? = null

    private val hmcpPlayerListener = object : HmcpPlayerListener {
        override fun onCloudDeviceStatus(message: String) {
            Logger.i("onCloudDeviceStatus: ${message}")
        }

        override fun onInterceptIntent(intentData: String) {
            Logger.i("onInterceptIntent: ${intentData}")
        }

        // 云端键盘状态
        override fun onCloudPlayerKeyboardStatusChanged(status: CloudPlayerKeyboardStatus?) {
            Logger.i("onCloudPlayerKeyboardStatusChanged: ${status}")
        }

        override fun onError(errorType: ErrorType, errorInfo: String) {
            Logger.i("HmcpPlayerListener onError errorType: $errorType errorInfo: $errorInfo")
        }

        // 启动游戏成功
        override fun onSuccess() {
            Logger.i("HmcpPlayerListener onSuccess")
        }

        // 游戏退出
        // 需要在该回调调用finish，退出 activity
        override fun onExitQueue() {
            Logger.i("onExitQueue")
        }

        // SDK内消息通知，包括⽀付消息等
        override fun onMessage(message: String?) {
            Logger.i("onMessage message: $message")
        }

        /**
         * SDK游戏过程中各状态发⽣变化时的回调
         */
        override fun onSceneChanged(sceneMessage: String?) {
            Logger.i("onSceneChanged sceneMessage: $sceneMessage")
        }

        override fun onNetworkChanged(networkState: NetWorkState?) {
            Logger.i("onNetworkChanged networkState: $networkState")
        }

        /**
         * @param status：状态值，可为 0、1、2
         * @param value：
         * status=0，value是采样周期内接受到的视频帧的总⼤⼩，单位：Byte；
         * status=1，value是采样周期内，渲染帧的总数；
         * status=2，value是采样周期内，平均解码耗时，单位是ms； *
         * @param data：附加信息，status=0，data为采样周期内最⼤的N帧⼤⼩，单位为Byte；status=其他，
        data⽆数据；
         */
        override fun onPlayStatus(status: Int, value: Long, data: String) {
            Logger.i("onPlayStatus status: $status value: $value data: $data")
        }

        /**
         * 使⽤状态回调接⼝
         * @param callback 状态信息
         */
        override fun HmcpPlayerStatusCallback(callback: String) {
            Logger.i("HmcpPlayerStatusCallback callback: $callback")
            val jsonObject = JSONObject(callback)
            val status = jsonObject.getInt(StatusCallbackUtil.STATUS)
            when (status) {
                Constants.STATUS_PLAY_INTERNAL -> {
                    hmcpVideoVIew?.play()
                }

                Constants.STATUS_START_PLAY -> {
                    // 开始播流
                }

                Constants.STATUS_STOP_PLAY -> {
                    if (tag == TAG_RETRY_CONNECT) {
                        // 停止成功
                        mRequestDeviceSuccess?.onStopPlay()
                    }
                }

                Constants.STATUS_WAIT_CHOOSE -> {
                    hmcpVideoVIew?.entryQueue()
                }

                Constants.STATUS_SWITCH_RESOLUTION -> {
                    // {"status":20,"data":"{\"switchResolution\":false,\"defaultChoiceId\":\"3\",\"resolutionList\":true}"}
                }

                Constants.STATUS_START_RECONNECTION -> {
                    // {"status":8,"data":""}
                }

                Constants.STATUS_OPERATION_STREAM_URL -> {
                    // {"status":14,"data":"{\"currentNetType\":0,\"currentApkType\":0}"}
                }


                Constants.STATUS_OPERATION_HMCP_ERROR -> {
                    // {"status":29,"data":"{\"errorMessage\":\"游戏已下架\",\"errorCode\":\"200108002\",\"errorCodeWithoutCid\":\"200108002\",\"status\":29}"}
                    val errorMessage = runCatching {
                        val dataInfo = jsonObject.getString(StatusCallbackUtil.DATA)
                        val dataInfoJSONObject = JSONObject(dataInfo)
                        return@runCatching dataInfoJSONObject.getString("errorMessage")
                    }.getOrElse { "启动游戏失败" }
                    mRequestDeviceSuccess?.onRequestDeviceFailed(errorMessage)

                }

                Constants.STATUS_OPERATION_INTERVAL_TIME -> {
                    // {"status":13,"data":"{\"message\":\"排队中，您前面还有1 人, 预计还需要5分钟\",\"time\":300,\"index\":1,\"waitTotalNum\":0,\"queues\":\"[]\"}"}
                }

                Constants.STATUS_RECEIVE_META_INFOS -> {
                    // {"status":33,"data":""}
                    // 获取到 serve 配置信息
                }

                Constants.STATUS_SWITCH_RESOLUTION_LIST -> {
                    // {"status":43,"data":"{\"switchResolutionList\":true,\"defaultChoiceId\":\"3\"}"}
                }

                Constants.STATUS_FIRST_FRAME_ARRIVAL -> {
                    hmcpVideoVIew?.hmcpPlayerListener = null
                    // 跳转远程页面
                    mRequestDeviceSuccess?.onRequestDeviceSuccess()
                }
            }
        }

        override fun onPlayerError(p0: String?, p1: String?) = Unit

        override fun onInputMessage(p0: String?) = Unit

        override fun onInputDevice(p0: Int, p1: Int) = Unit

        override fun onPermissionNotGranted(p0: String?) = Unit

        override fun onMiscResponse(p0: String?) = Unit
    }

    fun initSdk(context: Context) {
        Constants.IS_INFO = false
        Constants.IS_ERROR = false
        Constants.IS_DEBUG = false

        val bundle = Bundle()
        bundle.putString(HmcpManager.ACCESS_KEY_ID, HmcpSdk.BID)
        bundle.putString(HmcpManager.CHANNEL_ID, HmcpSdk.APP_CHANNEL)
        val hmcpManager = HmcpManager.getInstance()
        hmcpManager.init(bundle, context, object : OnInitCallBackListener {
            override fun success() {
                Logger.e("HmcpManager success")
            }

            override fun fail(failInfo: String?) {
                Logger.e("HmcpManager failInfo: $failInfo")
            }
        })
    }

    fun initHmcpVideoView(context: Context) {
        if (hmcpVideoVIew == null) {
            hmcpVideoVIew = HmcpVideoView(context)
        }

        hmcpVideoVIew?.hmcpPlayerListener = hmcpPlayerListener
    }

    fun play(
        userId: String,
        userToken: String,
        gameId: Int,
        pkgName: String,
        fastPlay: Boolean,
        channel: String,
        archives: Archives?,
        requestDeviceSuccess: RequestDeviceSuccess,
    ) {

        Logger.i("pkgName: $pkgName")
        Logger.i("BID: $BID")

        this.mRequestDeviceSuccess = requestDeviceSuccess;
        setUserInfo(userId, userToken, 0)

        val bundle = Bundle()
        bundle.putSerializable(HmcpVideoView.ORIENTATION, ScreenOrientation.LANDSCAPE)
        bundle.putInt(HmcpVideoView.PLAY_TIME, Int.MAX_VALUE)

        // 这里控制排队优先级 如果是 48 秒进
        if (fastPlay) {
            bundle.putInt(HmcpVideoView.PRIORITY, 2)
        } else {
            bundle.putInt(HmcpVideoView.PRIORITY, 1)
        }

        bundle.putString(HmcpVideoView.APP_NAME, pkgName)
        bundle.putString(HmcpVideoView.APP_CHANNEL, APP_CHANNEL)
        val cToken = CryptoUtils.generateCToken(pkgName, userId, userToken, BID, channel, ACCESS_KEY)
        bundle.putString(HmcpVideoView.C_TOKEN, cToken)

        bundle.putInt(HmcpVideoView.FPS_PERIOD, 1)
        bundle.putInt(HmcpVideoView.BAND_WIDTH_PEAK, 1)
        bundle.putInt(HmcpVideoView.BAND_WIDTH_PERIOD, 1)
        bundle.putInt(HmcpVideoView.VERTICAL_BACKGROUND, ResR.color.black)

        val cid = HmcpManager.getInstance().cloudId
        val bid = BID

        val protoData = getProtoData(userId, userToken, cid, gameId, bid)

        bundle.putString(HmcpVideoView.PAY_PROTO_DATA, protoData)

        val specificArchive = getSpecificArchive(gameId, archives)
        val hashMap = HashMap<String, Serializable>()
        hashMap["specificArchive"] = specificArchive
        val serializableMap = SerializableMap(hashMap)
        bundle.putSerializable(HmcpVideoView.TRANSMISSION_DATA_TO_SAAS, serializableMap)

        hmcpVideoVIew?.play(bundle)
    }

    private fun getSpecificArchive(gameId: Int, archives: Archives?): SpecificArchive {
        val specificArchive = SpecificArchive()
        specificArchive.uploadArchive = true
        specificArchive.isThirdParty = false
        specificArchive.gameId = gameId.toString()
        if (archives != null) {
            specificArchive.isThirdParty = true
            specificArchive.downloadUrl = archives.downLoadUrl
            specificArchive.md5 = archives.fileMD5
            kotlin.runCatching {
                archives.cid.toLong()
            }.onSuccess { cid ->
                specificArchive.cid = cid
            }.onFailure {
                specificArchive.cid = 0
            }
        }

        return specificArchive
    }

    fun getProtoData(
        userId: String,
        userToken: String,
        cid: String,
        gameId: Int,
        bid: String
    ): String? {
        val protoJSONObject = JSONObject()
        protoJSONObject.put("user_id", userId)
        protoJSONObject.put("token", userToken)
        protoJSONObject.put("cid", cid)
        protoJSONObject.put("game_id", gameId)
        protoJSONObject.put("platform", "android")
        protoJSONObject.put("bid", bid)
        protoJSONObject.put("haima_dev_id", userId)
        val byteArray = protoJSONObject.toString().toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun setUserInfo(userId: String, userToken: String, userType: Int) {
        if (hmcpVideoVIew == null) {
            return
        }

        val userInfo = UserInfo()
        userInfo.userId = userId
        userInfo.userToken = userToken
        userInfo.userType = userType
        hmcpVideoVIew!!.setUserInfo(userInfo)
    }

    fun removeView() {
        val parentViewGroup = hmcpVideoVIew?.parent as? ViewGroup
        if (parentViewGroup != null && hmcpVideoVIew != null) {
            parentViewGroup.removeView(hmcpVideoVIew)
        }
        hmcpVideoVIew = null
    }

    var tag = ""

    fun onDestroy(tag: String = "") {
        this.tag = tag
        hmcpVideoVIew?.onDestroy()
        val parentViewGroup = hmcpVideoVIew?.parent as? ViewGroup
        if (parentViewGroup != null && hmcpVideoVIew != null) {
            parentViewGroup.removeView(hmcpVideoVIew)
        }
        hmcpVideoVIew = null
    }
}