package com.gamexigua.open.gh.wxapi.model;

import okhttp3.Callback;

public interface IWXEntry {
    void getAccessToken(String token, Callback callback);
}
