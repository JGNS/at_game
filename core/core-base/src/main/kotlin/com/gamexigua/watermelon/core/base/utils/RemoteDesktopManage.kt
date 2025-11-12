package com.gamexigua.watermelon.core.base.utils

import android.os.Handler
import android.os.Message
import com.gamexigua.watermelon.core.base.mobileirdc.key.KeyCommandMappingByWebRTC
import com.gamexigua.watermelon.core.base.mobileirdc.task.key.KeyTask
import com.gamexigua.watermelon.core.base.mobileirdc.task.key.KeyTaskQueue
import com.gamexigua.watermelon.core.base.mobileirdc.task.key.KeyTaskStateListener
import com.gamexigua.watermelon.core.base.mobileirdc.key.KeyCommandCode
import com.gamexigua.watermelon.core.base.mobileirdc.manage.MobileirdcWebSocketData
import com.gamexigua.watermelon.core.base.mobileirdc.task.mouse.MouseTask
import com.gamexigua.watermelon.core.base.mobileirdc.task.mouse.MouseTaskQueue
import org.json.JSONArray
import org.json.JSONObject
import kotlin.experimental.or

/**
 * Created by timmy on 2020/7/7.
 *
 * 鼠标操作事件管理类
 */
class RemoteDesktopManage private constructor() {

    private var mMouseTaskQueue: MouseTaskQueue? = null
    private var mKeyTaskQueue: KeyTaskQueue? = null

    private var currentIsCloudGame = false
    private var mouseAbsEventState = false

    private var mouseLeftKeyIsPress = false
    private var mouseRightKeyIsPress = false
    private var mouseMiddleKeyIsPress = false

    companion object {

        const val JSON_ID = "id"
        const val JSON_MOUSELEFTKEY = "mouseLeftKey"
        const val JSON_KEYISPRESS = "keyIsPress"
        const val JSON_POINTX = "pointX"
        const val JSON_POINTY = "pointY"
        const val JSON_KEYCODE = "keyCode"
        const val JSON_SPECIAL_KYECODE = "specialKyeCode"

        const val MOUSE_SLEEP_TIME = 10
        const val HANDLER_MESSAGE_WHAT_SEND_MOUSE_MESSAGE = 999
        const val HANDLER_MESSAGE_WHAT_SEND_KEY_MESSAGE = 998

        private var instance: RemoteDesktopManage? = null
            get() {
                if (field == null) {
                    field = RemoteDesktopManage()
                }
                return field
            }

        @Synchronized
        fun get(): RemoteDesktopManage {
            return instance!!
        }
    }

    private var mHandler: Handler = Handler {
        val what = it.what
        if (what == HANDLER_MESSAGE_WHAT_SEND_MOUSE_MESSAGE) {
            // 发送鼠标消息事件
            val json: String = it.obj as String
            val jsonObject = JSONObject(json)
            val mouseLeftKey = jsonObject.getInt(JSON_MOUSELEFTKEY)
            val mouseKeyIsPress = jsonObject.getInt(JSON_KEYISPRESS)
            val mousePointX = jsonObject.getInt(JSON_POINTX)
            val mousePointY = jsonObject.getInt(JSON_POINTY)

            when (mouseLeftKey) {
                1 -> {
                    mouseLeftKeyIsPress = mouseKeyIsPress == 1
                }

                0 -> {
                    mouseRightKeyIsPress = mouseKeyIsPress == 1
                }

                2 -> {
                    mouseMiddleKeyIsPress = mouseKeyIsPress == 1
                }
            }

            val mouseMoveEvent = MobileirdcWebSocketData.getMouseAbsEvent2(mouseLeftKeyIsPress, mouseRightKeyIsPress, mouseMiddleKeyIsPress, mousePointX, mousePointY)
            mRemoteDesktopManageListener?.sendDataByText(MobileirdcWebSocketData.base64Encode2String(mouseMoveEvent).toByteArray())
        } else if (what == HANDLER_MESSAGE_WHAT_SEND_KEY_MESSAGE) {

            val json: String = it.obj as String
            val jsonObject = JSONObject(json)

            val id = jsonObject.getInt(JSON_ID)
            val jsonArray = jsonObject.get(JSON_KEYCODE) as JSONArray
            val specialCode = jsonObject.getInt(JSON_SPECIAL_KYECODE)

            val keyboardBodyJsonObject = JSONObject()
            keyboardBodyJsonObject.put("ctrl_key", specialCode)
            for (i in 0 until 6) {
                keyboardBodyJsonObject.put("key_${i}", jsonArray.optInt(i).toByte())
            }
            val keyboardEvent = MobileirdcWebSocketData.getKeyboardEvent(keyboardBodyJsonObject)
            mRemoteDesktopManageListener?.sendDataByText(MobileirdcWebSocketData.base64Encode2String(keyboardEvent).toByteArray())

        }
        false
    }

    fun build(currentIsCloudGame: Boolean, mouseAbsEventState: Boolean) {
        this.currentIsCloudGame = currentIsCloudGame
        this.mouseAbsEventState = mouseAbsEventState
    }

    fun release() {
        mRemoteDesktopManageListener = null
        if (mMouseTaskQueue != null) {
            mMouseTaskQueue?.stop()
            mMouseTaskQueue = null
        }
        mHandler.removeCallbacksAndMessages(null)
    }

    @Synchronized
    fun addMouseBtnMessage(id: Long, mouseLeftKey: Int, keyIsPress: Int, x: Int, y: Int) {
        if (mMouseTaskQueue == null) {
            mMouseTaskQueue = MouseTaskQueue(1)
            mMouseTaskQueue!!.start()
        }

        val jsonObject = JSONObject()
        jsonObject.put(JSON_ID, id)
        jsonObject.put(JSON_MOUSELEFTKEY, mouseLeftKey)
        jsonObject.put(JSON_KEYISPRESS, keyIsPress)
        jsonObject.put(JSON_POINTX, x)
        jsonObject.put(JSON_POINTY, y)

        val printTask = MouseTask(jsonObject.toString()) { json -> // 发送鼠标事件
            val msg = Message()
            msg.what = HANDLER_MESSAGE_WHAT_SEND_MOUSE_MESSAGE
            msg.obj = json
            mHandler.sendMessage(msg)
        }

        mMouseTaskQueue?.add(printTask)
    }

    /**
     * 默认的按键list
     */
    private val defaultPressKeyList: MutableList<Byte> = mutableListOf()

    /**
     * 特殊字符按键的按键list
     */
    private val specialPressKeyList: MutableList<Byte> = mutableListOf()

    @Synchronized
    fun addKeyEventMessage(id: Long, isPress: Int, keyCode: Byte, specialKyeCode: Byte) {
        addKeyEventMessage(id, isPress, byteArrayOf(keyCode), byteArrayOf(specialKyeCode))
    }

    @Synchronized
    fun addKeyEventMessage(id: Long, isPress: Int, defaultKeyCodeArray: ByteArray?, specialKyeCodeArray: ByteArray?) {
        if (mKeyTaskQueue == null) {
            mKeyTaskQueue = KeyTaskQueue(1)
            mKeyTaskQueue!!.start()
        }

        // 默认的按键状态
        val KEY_STATE_DEFAULT = -1
        // 按键状态没有任何改变
        val KEY_STATE_NO_CHANGE = 0
        // 按键状态有改变
        val KEY_STATE_CHANGE = 1

        var keyStateChange = KEY_STATE_DEFAULT

        // 首先判断按键是否是按下的
        if (isPress == 1) {
            // 首先判断普通按键
            if (defaultKeyCodeArray != null) {
                for (defaultKeyCode in defaultKeyCodeArray) {
                    if (!defaultPressKeyList.contains(defaultKeyCode)) {
                        // 添加这个按键之前, 判断 size 是否==于6,因为按键同时支持六个长按
                        if (defaultPressKeyList.size == 6) {
                            defaultPressKeyList.removeAt(0)
                        }
                        defaultPressKeyList.add(defaultKeyCode)
                        keyStateChange = KEY_STATE_CHANGE
                    } else {
                        if (keyStateChange == KEY_STATE_DEFAULT) {
                            keyStateChange = KEY_STATE_NO_CHANGE
                        }
                    }
                }
            }

            if (specialKyeCodeArray != null) {
                for (specialKyeCode in specialKyeCodeArray) {
                    if (!specialPressKeyList.contains(specialKyeCode)) {
                        // 添加这个按键之前, 判断 size 是否==于6,因为按键同时支持六个长按
                        specialPressKeyList.add(specialKyeCode)
                        keyStateChange = KEY_STATE_CHANGE
                    } else {
                        if (keyStateChange == KEY_STATE_DEFAULT) {
                            keyStateChange = KEY_STATE_NO_CHANGE
                        }
                    }
                }
            }

        } else {
            if (defaultKeyCodeArray != null) {
                for (defaultKeyCode in defaultKeyCodeArray) {
                    if (defaultPressKeyList.contains(defaultKeyCode)) {
                        defaultPressKeyList.remove(defaultKeyCode)
                        keyStateChange = KEY_STATE_CHANGE
                    } else {
                        if (keyStateChange == KEY_STATE_DEFAULT) {
                            keyStateChange = KEY_STATE_NO_CHANGE
                        }
                    }
                }
            }

            if (specialKyeCodeArray != null) {
                for (specialKyeCode in specialKyeCodeArray) {
                    if (specialPressKeyList.contains(specialKyeCode)) {
                        specialPressKeyList.remove(specialKyeCode)
                        keyStateChange = KEY_STATE_CHANGE

                    } else {
                        if (keyStateChange == KEY_STATE_DEFAULT) {
                            keyStateChange = KEY_STATE_NO_CHANGE
                        }
                    }
                }
            }
        }

        /**
         * 云游戏状态下屏蔽一些按键
         *
         * win
         * alt tab
         *
         * alt f4
         *
         * ctrl alt del
         */

        if (currentIsCloudGame) {
            // 检测是否有win
            if (checkHasWINCode(specialPressKeyList)) {
                defaultPressKeyList.clear()
                specialPressKeyList.clear()
            }

            if (checkHasALtAndTabCode(defaultPressKeyList, specialPressKeyList)) {
                defaultPressKeyList.clear()
                specialPressKeyList.clear()
            }

            if (checkHasALtAndF4Code(defaultPressKeyList, specialPressKeyList)) {
                defaultPressKeyList.clear()
                specialPressKeyList.clear()
            }

            if (checkHasCtrlAndAltAndDelCode(defaultPressKeyList, specialPressKeyList)) {
                defaultPressKeyList.clear()
                specialPressKeyList.clear()
            }
        }

        if (keyStateChange == KEY_STATE_CHANGE) {
            notifyQueue(id, isPress)
        }
    }

    /**
     * 特殊字符按键的按键list
     */
    private val rockerKeyCodeList: MutableList<Byte> = mutableListOf()

    fun addRockerKeyEventMessage(rockerKeyCodeArray: ByteArray) {
        // 添加方向按键的操作事件
        defaultPressKeyList.removeAll(rockerKeyCodeList)
        rockerKeyCodeList.clear()
        defaultPressKeyList.addAll(rockerKeyCodeArray.toList())
        rockerKeyCodeList.addAll(rockerKeyCodeArray.toList())
        notifyQueue(System.currentTimeMillis(), 1)
    }

    fun remoteAllRockerKeyEventMessage() {
        defaultPressKeyList.removeAll(rockerKeyCodeList)
        rockerKeyCodeList.clear()
        addKeyEventMessage(System.currentTimeMillis(), 0, null, null)
        notifyQueue(System.currentTimeMillis(), 0)
    }

    fun resetAllCode() {
        defaultPressKeyList.clear()
        specialPressKeyList.clear()
        notifyQueue(System.currentTimeMillis(), 0)
    }

    private fun notifyQueue(id: Long, isPress: Int) {
        var shiftCode: Byte = 0
        for (specialCode in specialPressKeyList) {
            shiftCode = shiftCode or specialCode
        }

        val jsonObject = JSONObject()
        jsonObject.put(JSON_ID, id)
        jsonObject.put(JSON_KEYISPRESS, isPress)
        val jsonArray = JSONArray(defaultPressKeyList)

        jsonObject.put(JSON_KEYCODE, jsonArray)
        jsonObject.put(JSON_SPECIAL_KYECODE, shiftCode)

        val printTask = KeyTask(jsonObject.toString(), object : KeyTaskStateListener {
            override fun onSuccess(json: String) {
                // 发送按键事件
                val msg = Message()
                msg.what = HANDLER_MESSAGE_WHAT_SEND_KEY_MESSAGE
                msg.obj = json
                mHandler.sendMessage(msg)
            }
        })

        mKeyTaskQueue?.add(printTask)
    }

    /**
     * 移动鼠标，绝对坐标
     */
    fun moveMouseByAbsolute(moveX: Int, moveY: Int, is_x_relative: Boolean = false, is_y_relative: Boolean = false) {
        val mouseMoveEvent =
            MobileirdcWebSocketData.getMouseAbsEvent2(mouseLeftKeyIsPress, mouseRightKeyIsPress, mouseMiddleKeyIsPress, moveX, moveY, is_x_relative = is_x_relative, is_y_relative = is_y_relative)
        mRemoteDesktopManageListener?.sendDataByText(MobileirdcWebSocketData.base64Encode2String(mouseMoveEvent).toByteArray())
    }

    fun changeMouseLeftKeyState(mouseLeftKeyIsPress: Boolean) {
        this.mouseLeftKeyIsPress = mouseLeftKeyIsPress
    }

    fun changeMouseRightKeyState(mouseRightKeyIsPress: Boolean) {
        this.mouseRightKeyIsPress = mouseRightKeyIsPress
    }

    fun changeMouseMiddleKeyState(mouseMiddleKeyIsPress: Boolean) {
        this.mouseMiddleKeyIsPress = mouseMiddleKeyIsPress
    }

    private var mRemoteDesktopManageListener: RemoteDesktopManageListener? = null

    fun setRemoteDesktopManageListener(remoteDesktopManageListener: RemoteDesktopManageListener) {
        this.mRemoteDesktopManageListener = remoteDesktopManageListener
    }


    interface RemoteDesktopManageListener {
        fun sendDataByText(byteArray: ByteArray)

        fun sendDataByText(byteStr: String)
    }

    private fun checkHasWINCode(specialKyeCodeArray: MutableList<Byte>): Boolean {
        specialKyeCodeArray.forEach { code ->
            if (code == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_WIN] || code == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_WIN_RIGHT]) {
                return true
            }
        }
        return false
    }

    /**
     * 判断是否有 ALT + TAB
     */
    private fun checkHasALtAndTabCode(
        defaultPressKeyList: MutableList<Byte>,
        specialPressKeyList: MutableList<Byte>,
    ): Boolean {
        var hasAltKey = false
        var hasTabKey = false

        defaultPressKeyList.forEach { specialKeyCode ->
            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_TAB]) {
                hasTabKey = true
            }
        }

        specialPressKeyList.forEach { specialKeyCode ->
            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_ALT_LEFT] || specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_ALT_RIGHT]) {
                hasAltKey = true
            }
        }
        return hasAltKey && hasTabKey
    }

    /**
     * 判断是否有 Alt + F4
     */
    private fun checkHasALtAndF4Code(
        defaultPressKeyList: MutableList<Byte>,
        specialPressKeyList: MutableList<Byte>,
    ): Boolean {
        var hasAltKey = false
        var hasF4Key = false

        defaultPressKeyList.forEach { specialKeyCode ->
            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_F4]) {
                hasF4Key = true
            }
        }

        specialPressKeyList.forEach { specialKeyCode ->
            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_ALT_LEFT] || specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_ALT_RIGHT]) {
                hasAltKey = true
            }
        }
        return hasAltKey && hasF4Key
    }

    /**
     * 判断是否有 Alt + CTRL + Del
     */
    fun checkHasCtrlAndAltAndDelCode(
        defaultPressKeyList: MutableList<Byte>,
        specialPressKeyList: MutableList<Byte>,
    ): Boolean {
        var hasAltKey = false
        var hasCtrlKey = false
        var hasDelKey = false

        defaultPressKeyList.forEach { specialKeyCode ->
            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_DEL] || specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_NUM_DEL]) {
                hasDelKey = true
            }
        }

        specialPressKeyList.forEach { specialKeyCode ->
            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_ALT_LEFT] || specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_ALT_RIGHT]) {
                hasAltKey = true
            }

            if (specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_CTRL_LEFT] || specialKeyCode == KeyCommandMappingByWebRTC.keyCommand[KeyCommandCode.COMMAND_CTRL_RIGHT]) {
                hasCtrlKey = true
            }
        }
        return hasAltKey && hasCtrlKey && hasDelKey
    }
}
