package com.gamexigua.watermelon.core.base.mobileirdc.task.mouse;

import com.gamexigua.watermelon.core.base.utils.RemoteDesktopManage;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Created by timmy on 2020/4/8.
 */
public class MouseTask implements MouseITask {
    private String mouseEventJson;
    private MouseTaskStateListener mTaskStateListener;

    public MouseTask(String json, MouseTaskStateListener taskStateListener) {
        this.mouseEventJson = json;
        mTaskStateListener = taskStateListener;
    }

    @Override
    public void run() {
        try {
            JSONObject jsonObject = new JSONObject(mouseEventJson);
            int keyIsPress = jsonObject.getInt(RemoteDesktopManage.JSON_KEYISPRESS);

            if (keyIsPress == 0) {
                // 判断当前消息是抬起鼠标的消息, 如果是抬起鼠标 则sleep时间
                Thread.sleep(RemoteDesktopManage.MOUSE_SLEEP_TIME);
            }
        } catch (InterruptedException | JSONException e) {
            e.printStackTrace();
        }


        if (mTaskStateListener != null) {
            // 发送鼠标事件
            mTaskStateListener.onSuccess(mouseEventJson);
        }
    }
}
