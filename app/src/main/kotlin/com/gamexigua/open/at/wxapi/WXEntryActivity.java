package com.gamexigua.open.at.wxapi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.gamexigua.open.at.wxapi.presenter.IWXEntryPresenter;
import com.gamexigua.open.at.wxapi.presenter.WXEntryPresenter;
import com.gamexigua.open.at.wxapi.view.IWXEntryView;
import com.gamexigua.watermelon.core.base.event.WXLoginEvent;
import com.gamexigua.watermelon.core.common.constant.TencentConfig;
import com.orhanobut.logger.Logger;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import org.greenrobot.eventbus.EventBus;

public class WXEntryActivity extends Activity implements IWXAPIEventHandler, IWXEntryView {

    public static final String APP_ID = TencentConfig.WX_APP_ID;
    private IWXAPI iwxapi;
    private IWXEntryPresenter iWXEntryPresenter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initPresenter();

        iwxapi = WXAPIFactory.createWXAPI(this, APP_ID, true);
        iwxapi.handleIntent(getIntent(), this);
    }

    private void initPresenter() {
        if (iWXEntryPresenter == null) {
            iWXEntryPresenter = new WXEntryPresenter(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (iwxapi != null) {
            iwxapi.handleIntent(intent, this);
        }
    }

    /**
     * 请求发出
     */
    @Override
    public void onReq(BaseReq baseReq) {
        Logger.i("WXEntryActivity onReq: " + baseReq);
    }

    /**
     * 请求返回
     */
    @Override
    public void onResp(BaseResp resp) {
        Log.i("WX","WX:微信登录onResp：" + resp);
        if (resp.getType() == 1) {
            if (resp.errCode == BaseResp.ErrCode.ERR_OK) {
                SendAuth.Resp resp2 = (SendAuth.Resp) resp;
                String code = resp2.code;

                WXLoginEvent wxLoginEvent = new WXLoginEvent(code);
                EventBus.getDefault().post(wxLoginEvent);
                finish();
            } else {
                // 取消操作
                WXLoginEvent wxLoginEvent = new WXLoginEvent(resp.errCode);
                EventBus.getDefault().post(wxLoginEvent);
                finish();
            }
        }
    }

    @Override
    public void onGetAccessTokenSuccess(String openId, String unionId) {
        WXLoginEvent successEvent = new WXLoginEvent(openId, unionId);
        EventBus.getDefault().post(successEvent);
        finish();
    }

    @Override
    public void onGetAccessTokenFailed() {
        WXLoginEvent wxLoginEvent = new WXLoginEvent(TencentConfig.WX_GET_ACCESS_TOKEN_FAILED);
        EventBus.getDefault().post(wxLoginEvent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (iWXEntryPresenter != null) {
            iWXEntryPresenter.onDestroy();
        }
        iWXEntryPresenter = null;
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }
}
