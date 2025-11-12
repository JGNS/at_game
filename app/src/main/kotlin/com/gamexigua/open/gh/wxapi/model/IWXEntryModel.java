package com.gamexigua.open.gh.wxapi.model;

import com.gamexigua.watermelon.core.common.constant.TencentConfig;

import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;

public class IWXEntryModel implements IWXEntry {
    public OkHttpClient okHttpClient;

    public IWXEntryModel() {
        okHttpClient = new OkHttpClient();
    }

    @Override
    public void getAccessToken(String token, Callback callback) {
        String path = "https://api.weixin.qq.com/sns/oauth2/access_token" +
                "?" +
                "appid" + "=" + TencentConfig.WX_APP_ID +
                "&" +
                "secret" + "=" + TencentConfig.WX_SECRET +
                "&" +
                "code" + "=" + token +
                "&" +
                "grant_type" + "=" + "authorization_code";

        Request okHttpRequest = new Request.Builder()
                .url(path)
                .get()
                .build();

        okHttpClient.newCall(okHttpRequest)
                .enqueue(callback);
    }
}
