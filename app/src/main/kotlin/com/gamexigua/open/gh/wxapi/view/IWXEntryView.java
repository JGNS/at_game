package com.gamexigua.open.gh.wxapi.view;

public interface IWXEntryView {
    void onGetAccessTokenSuccess(String openId, String unionId);

    void onGetAccessTokenFailed();
}
