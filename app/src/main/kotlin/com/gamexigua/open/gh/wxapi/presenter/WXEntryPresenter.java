package com.gamexigua.open.gh.wxapi.presenter;


import androidx.annotation.NonNull;

import com.gamexigua.open.gh.wxapi.model.IWXEntry;
import com.gamexigua.open.gh.wxapi.model.IWXEntryModel;
import com.gamexigua.open.gh.wxapi.view.IWXEntryView;
import com.gamexigua.watermelon.core.model.user.WXAccessToken;
import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class WXEntryPresenter implements IWXEntryPresenter {

    public IWXEntryView iwxEntryView;
    public IWXEntry iWXEntry;

    public WXEntryPresenter(IWXEntryView iwxEntryView) {
        this.iwxEntryView = iwxEntryView;
        initIWXEntryModel();
    }

    @Override
    public void getAccessToken(String token) {
        iWXEntry.getAccessToken(token, new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                e.printStackTrace();
                call.cancel();
                iwxEntryView.onGetAccessTokenFailed();
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                ResponseBody responseBody = response.body();
                if (responseBody != null) {
                    try {
                        String json = responseBody.string();
                        Moshi moshi = new Moshi.Builder().build();
                        JsonAdapter<WXAccessToken> jsonAdapter = moshi.adapter(WXAccessToken.class);
                        WXAccessToken wxAccessToken = jsonAdapter.fromJson(json);
                        if (wxAccessToken != null) {
                            String openId = wxAccessToken.getOpenId();
                            String unionId = wxAccessToken.getUnionId();
                            iwxEntryView.onGetAccessTokenSuccess(openId, unionId);
                            return;
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                iwxEntryView.onGetAccessTokenFailed();
            }
        });
    }

    @Override
    public void onDestroy() {
        iwxEntryView = null;
    }

    private void initIWXEntryModel() {
        iWXEntry = new IWXEntryModel();
    }
}
