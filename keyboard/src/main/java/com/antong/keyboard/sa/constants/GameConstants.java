package com.antong.keyboard.sa.constants;

public class GameConstants {

    public static ControllerStatus controllerStatus = ControllerStatus.Normal;

    // 默认控制方法的userId
    public static final String defaultControllerUserId = "64f6ed6a466d416d308dc52b";

    // 是否展示游戏设置按钮引导层
    public static final String showGuide = "showGuide";
    // 是否开启振动
    public static final String vibrable = "vibrable";
    // 是否开启声音
    public static final String volumeSwitch = "volumeSwitch";
    // 鼠标灵敏度
    public static final String mouseSensitivity = "mouseSensitivity";
    // 鼠标配置
    public static final String mouseMode = "mouseMode";

    // 操作键位配置类型
    public static final int gamepadConfig = 1;
    public static final int keyboardConfig = 2;

    // 默认操作方式
    public static final int keyboardControl = 1;
    public static final int gamepadControl = 2;

    public static final int mouseUp = 1;
    public static final int mouseDown = -1;
    public static final int mouseDefault = 0;

    // 手柄十字摇杆8个方向
    // 中
    public static final int rockerCenter = 0;

    // 上
    public static final int rockerUp = 1;

    // 下
    public static final int rockerDown = 2;

    // 左
    public static final int rockerLeft = 4;

    // 右上
    public static final int rockerUpLeft = 5;

    // 左下
    public static final int rockerDownLeft = 6;

    // 右
    public static final int rockerRight = 8;

    // 右上
    public static final int rockerUpRight = 9;

    // 右下
    public static final int rockerDownRight = 10;

    // 菜单
    public static final int gamepadMenuValue = 16;

    // 设置
    public static final int gamepadSettingValue = 32;

    public static final int gamepadButtonAValue = 4096;
    public static final int gamepadButtonBValue = 8192;
    public static final int gamepadButtonXValue = 16384;
    public static final int gamepadButtonYValue = 32768;

    public static final int gamepadButtonLSValue = 64;
    public static final int gamepadButtonLBValue = 256;
    public static final int gamepadButtonRSValue = 128;
    public static final int gamepadButtonRBValue = 512;

    public static final int gamepadButtonTValue = 255;

    public static final int rockerOffsetMul = 32767;
}
