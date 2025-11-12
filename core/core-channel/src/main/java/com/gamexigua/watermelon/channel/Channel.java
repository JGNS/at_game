package com.gamexigua.watermelon.channel;

import android.app.Application;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.bytedance.applog.AppLog;
import com.bytedance.applog.IOaidObserver;
import com.bytedance.applog.InitConfig;
import com.bytedance.applog.convert.hume.readapk.HumeSDK;
import com.bytedance.applog.game.GameReportHelper;
import com.bytedance.applog.util.UriConstants;
import com.gamexigua.watermelon.core.channel.BuildConfig;
import com.github.gzuliyujiang.oaid.DeviceID;
import com.github.gzuliyujiang.oaid.DeviceIdentifier;
import com.github.gzuliyujiang.oaid.IGetter;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.kwai.monitor.payload.TurboHelper;

import java.io.IOException;
import java.util.Objects;

/**
 * @noinspection SpellCheckingInspection
 */
public class Channel {
    static volatile Channel defaultInstance;

    private final String DOUYIN = "douyin_";
    private final String KUAISHOU = "kuaishou_";

    private boolean isDouYin = false;
    private boolean isKuaiShow = false;

    private String channel = "";
    private String childChannel = "";
    private String oaid = "";

    private int userCharge2 = 0;

    public ApiCallback mApiCallback;

    public static Channel getDefault() {
        Channel instance = defaultInstance;
        if (instance == null) {
            synchronized (Channel.class) {
                instance = Channel.defaultInstance;
                if (instance == null) {
                    instance = Channel.defaultInstance = new Channel();
                }
            }
        }
        return instance;
    }

    private Channel() {
    }

    public void init(Context context, String channel) {
        // Log.i("channel", "init channel " + channel);
        this.channel = channel;
        // 校验是否是抖音_快手
        if (channel.startsWith(DOUYIN)) {
            isDouYin = true;
            initByDouYin(context, channel);
        } else if (channel.startsWith(KUAISHOU)) {
            isKuaiShow = true;
            initByKuaiShou(context, channel);
        } else {
            mApiCallback = new ApiCallback();
        }
    }

    public void initOAID(Context context) {
        // 获取 oaid
        DeviceIdentifier.register((Application) context);
        DeviceID.getOAID(context, new IGetter() {
            @Override
            public void onOAIDGetComplete(String result) {
                Log.i("DeviceID", "onOAIDGetComplete： " + result);
                if (DeviceID.supportedOAID(context)) {
                    oaid = result;
                    Log.i("DeviceID", "OAID supported:" + oaid);
                } else {
                    try {
                        oaid = String.valueOf(AdvertisingIdClient.getAdvertisingIdInfo(context));
                    } catch (Exception e) {
                        oaid = "";
                        Log.i("DeviceID", "OAID Exception" + oaid);
                    }
                    Log.i("DeviceID", "OAID not supported" + oaid);
                }
            }

            @Override
            public void onOAIDGetError(Exception error) {

            }
        });
    }

    /**
     * 抖音初始化
     */
    private void initByDouYin(Context context, String channel) {
        // 获取分包后的渠道号
        childChannel = HumeSDK.getChannel(context);

        InitConfig initConfig = new InitConfig(Config.DOUYIN_APPID, channel);
        initConfig.setUriConfig(UriConstants.DEFAULT);
        initConfig.setImeiEnable(false);
        initConfig.setAutoTrackEnabled(true);

        initConfig.setLogEnable(false);
        initConfig.setMacEnable(false);
        initConfig.setAndroidIdEnabled(true);
        initConfig.setGaidEnabled(false);
        initConfig.setOaidEnabled(false);
        initConfig.setOperatorInfoEnabled(false);
        initConfig.setAutoStart(false);

        AppLog.setEncryptAndCompress(true);
        AppLog.init(context, initConfig);
        // Log.i("channel", "douyin channel: " + channel + " childChannel: " + childChannel);
    }

    /**
     * 初始化快手
     */
    private void initByKuaiShou(Context context, String channel) {
        // 获取分包后的渠道号
        childChannel = TurboHelper.getChannel(context);
        // Log.i("channel", "kauishou channel: " + channel + " childChannel: " + childChannel);
        mApiCallback = new ApiCallback();
    }

    /**
     * 用户授权后调用如下方法开始数据采集
     */
    public void start() {
        if (isDouYin) {
            AppLog.start();

            // 获取 OAID
            IOaidObserver iOaidObserver = new IOaidObserver() {
                @Override
                public void onOaidLoaded(Oaid oaid) {
                    Channel.this.oaid = oaid.id;
                    AppLog.removeOaidObserver(this);
                }
            };
            AppLog.setOaidObserver(iOaidObserver);
        }
    }

    /**
     * 发送激活
     */
    public void activation(String token) {
        if (mApiCallback != null) {
            mApiCallback.activation(oaid, channel, token);
        }
    }

    /**
     * 注册事件
     *
     * @param method 注册方式 phone weixin qq
     */
    public void register(LoginMethod method, String token) {
        if (isDouYin) {
            // 内置事件: “注册” ，属性：注册方式，是否成功，属性值为：wechat ，true
            GameReportHelper.onEventRegister(method.toString(), true);
        } else {
            if (mApiCallback != null) {
                mApiCallback.register(oaid, channel, token);
            }
        }
    }

    public void login(LoginMethod method) {
        if (isDouYin) {
            GameReportHelper.onEventLogin(method.toString(), true);
        }
    }

    /**
     * 支付事件上报
     * 商品类型 Product Type
     * //内置事件 “支付”，属性：商品类型，商品名称，商品ID，商品数量，支付渠道，币种，是否成功（必传），金额（必传）
     *
     * @param productType 商品类型
     * @param productName 商品名称
     * @param productID   商品ID
     */
    public void pay(String productType, String productName, String productID, int productNum, String payChannel, boolean isSucceed, int amount) {
        if (isDouYin) {
            GameReportHelper.onEventPurchase(productType, productName, productID, productNum, payChannel, "¥", true, amount);
        }
    }

    public void pay(boolean isSucceed, int amount) {
        if (isDouYin) {
            GameReportHelper.onEventPurchase("", "", "", 1, "", "¥", isSucceed, amount);
        }
    }

    // 设置您自己的账号体系ID或设备ID, 并保证其唯一性 ！
    public void setUserUniqueID(String uniqueID) {
        if (isDouYin) {
            AppLog.setUserUniqueID(uniqueID);
        }
    }

    /**
     * 返回渠道, 如果有子渠道的情况下, 返回的是子渠道
     */
    public String getChannel() {
        if (BuildConfig.DEBUG) {
            return ChannelConst.TEST;
        }
        if (!TextUtils.isEmpty(childChannel)) {
            return childChannel;
        }
        return channel;
    }

    public String getOAID() {
        return oaid;
    }

    public boolean isHUAWEI() {
        return Objects.equals(channel, ChannelConst.HUAWEI);
    }

    public boolean isXIAOMI() {
        return Objects.equals(channel, ChannelConst.XIAOMI);
    }

    public boolean isDouYin() {
        return Objects.equals(channel, ChannelConst.DOUYIN);
    }

    public boolean isTEST() {
        return Objects.equals(channel, ChannelConst.TEST);
    }

    /**
     * 关闭广告的渠道
     */
    public boolean closeAD() {
        return isHUAWEI() || isXIAOMI();
    }

    /**
     * 关闭游戏商城
     */
    public boolean closeGameMall() {
//        return isHUAWEI() || isXIAOMI() || isDouYin();
        return true;
    }

    public boolean closeFeedback() {
        return isHUAWEI() || isXIAOMI();
    }

    /**
     * 判断当前的渠道包是否是开启了免费渠道
     */
    public boolean isFreeTimeChannel() {
        return userCharge2 == 1;
    }

    public void setUserCharge2(int userCharge2) {
        this.userCharge2 = userCharge2;
    }
}