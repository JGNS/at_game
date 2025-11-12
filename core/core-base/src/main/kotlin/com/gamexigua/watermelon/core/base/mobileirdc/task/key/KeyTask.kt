package com.gamexigua.watermelon.core.base.mobileirdc.task.key

import com.gamexigua.watermelon.core.base.utils.RemoteDesktopManage
import org.json.JSONObject

/**
 * Created by timmy on 2020/4/10.
 */
class KeyTask(json: String, listener: KeyTaskStateListener) : KeyITask {

    private var keyEventJson = json
    private val keyTaskStateListener = listener

    override fun run() {
        val jsonObject = JSONObject(keyEventJson)
        val isPress = jsonObject.getInt(RemoteDesktopManage.JSON_KEYISPRESS)

        if (isPress == 0) {
            // 判断当前消息是抬起按键的消息, 如果是抬起鼠标 则sleep时间
            Thread.sleep(RemoteDesktopManage.MOUSE_SLEEP_TIME.toLong())
        }

        keyTaskStateListener.onSuccess(keyEventJson)
    }
}