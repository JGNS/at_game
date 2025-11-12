package com.gamexigua.open.at.wxapi.view;

public interface IWXEntryView {
    void onGetAccessTokenSuccess(String openId, String unionId);

    void onGetAccessTokenFailed();
}
