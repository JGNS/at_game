package com.cloudpc.keyboard.utils;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.BukayunKeyboardData;
import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.model.NormalButtonViewModel;
import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;

import java.util.ArrayList;
import java.util.List;

/**
 * 布卡云键盘和腾讯云键盘互转
 */
public class VKToolFactory {

    public static float pixelPerUIPoint;
    public static int FACTORY_WIDTH = 1920;
    public static int FACTORY_HEIGHT = 1080;

    public static List<BaseButtonModel> bukayunKeyboardToTencentKeyboard(
            List<BukayunKeyboardData> bukayunKeyboardDataList) {

        pixelPerUIPoint = FACTORY_WIDTH / 1920.0f;

        List<BaseButtonModel> list = new ArrayList<>();
        for (BukayunKeyboardData bukayunKeyboardDatum : bukayunKeyboardDataList) {
            int keyType = bukayunKeyboardDatum.getKeyType();
            BaseButtonModel baseButtonModel = null;
            if (keyType == 1) {
                baseButtonModel = bukayunKeyboardToTencentKeyboard(FACTORY_WIDTH, FACTORY_HEIGHT, bukayunKeyboardDatum);
            } else if (keyType == 2) {
                // 轮盘
                baseButtonModel = bukayunRocketToTencentRocket(FACTORY_WIDTH, FACTORY_HEIGHT, bukayunKeyboardDatum);
            }

            if (baseButtonModel != null) {
                list.add(baseButtonModel);
            }
        }
        return list;
    }

    private static NormalButtonModel bukayunKeyboardToTencentKeyboard(int screenWidth, int screenHeight, BukayunKeyboardData bukayunKeyboard) {
        NormalButtonModel normalButtonModel = new NormalButtonModel();
        normalButtonModel.clickMode = IBaseButton.ClickMode.NORMAL.getName();

        NormalButtonViewModel normalButtonViewModel = new NormalButtonViewModel();
        NormalButtonViewModel pressedButtonViewModel = new NormalButtonViewModel();

        int scanCode = bukayunKeyboard.getScanCode();

        normalButtonViewModel.textColor = "#FFFFFF";
        normalButtonViewModel.textSize = "20";
        normalButtonViewModel.textContent = "";

        pressedButtonViewModel.textColor = "#2684FF";
        pressedButtonViewModel.textContent = "";
        pressedButtonViewModel.textSize = "20";

        if (BuKaYunKeyScanCode.isMouse(scanCode)) {
            setMouseKeyboardInfo(bukayunKeyboard, normalButtonModel, normalButtonViewModel, pressedButtonViewModel);
        } else if (BuKaYunKeyScanCode.isNumber(scanCode)) {
            setNumberKeyboardInfo(bukayunKeyboard, normalButtonModel, normalButtonViewModel, pressedButtonViewModel);
        } else if (BuKaYunKeyScanCode.isF1ToF12(scanCode)) {
            setF1ToF12KeyboardInfo(bukayunKeyboard, normalButtonModel, normalButtonViewModel, pressedButtonViewModel);
        } else if (BuKaYunKeyScanCode.isLetter(scanCode)) {
            setLetterKeyboardInfo(bukayunKeyboard, normalButtonModel, normalButtonViewModel, pressedButtonViewModel);
        } else {
            setKeyboardInfo(bukayunKeyboard, normalButtonModel, normalButtonViewModel, pressedButtonViewModel);
        }

        normalButtonModel.pressedViewModel = pressedButtonViewModel;
        normalButtonModel.normalViewModel = normalButtonViewModel;

        normalButtonModel.description = bukayunKeyboard.getKeyboardDescription();

        float leftMarginPercent = (float) (bukayunKeyboard.getLeftMargin() / 100.0D);
        float topMarginPercent = (float) (bukayunKeyboard.getTopMargin() / 100.0D);

        normalButtonModel.left = EditUtil.pixelPercentString(leftMarginPercent);
        normalButtonModel.top = EditUtil.pixelPercentString(topMarginPercent);

        if (normalButtonModel.key.equals("keyboard_Space")) {
            normalButtonModel.width = "100";
            normalButtonModel.height = "100";
        } else {
            float keyboardWidth = (bukayunKeyboard.getWidth() / 100.0f) * screenWidth;
            float keyboardHeight = (bukayunKeyboard.getHeight() / 100.0f) * screenWidth;
            normalButtonModel.width = EditUtil.pixelPercentString(keyboardWidth / (float) screenWidth);
            normalButtonModel.height = EditUtil.pixelPercentString(keyboardHeight / (float) screenWidth);
        }

        return normalButtonModel;
    }

    private static void setMouseKeyboardInfo(
            BukayunKeyboardData bukayunKeyboardData,
            NormalButtonModel normalButtonModel,
            NormalButtonViewModel normalButtonViewModel,
            NormalButtonViewModel pressedButtonViewModel) {
        int scanCode = bukayunKeyboardData.getScanCode();

        normalButtonModel.key = KeyboardKeyFactory.getTencentKey(scanCode);
        String textContent = KeyboardContentFactory.getTencentContent(scanCode);
        normalButtonViewModel.textContent = textContent;
        pressedButtonViewModel.textContent = textContent;

        switch (scanCode) {
            case BuKaYunKeyScanCode.MOUSE_LEFT:
                normalButtonViewModel.iconFileName = "tcg_mouse_left_normal";
                pressedButtonViewModel.iconFileName = "tcg_mouse_left_pressed";
                break;
            case BuKaYunKeyScanCode.MOUSE_RIGHT:
                normalButtonViewModel.iconFileName = "tcg_mouse_right_normal";
                pressedButtonViewModel.iconFileName = "tcg_mouse_right_pressed";
                break;
            case BuKaYunKeyScanCode.MOUSE_MIDDLE:
                normalButtonViewModel.iconFileName = "tcg_mouse_middle_normal";
                pressedButtonViewModel.iconFileName = "tcg_mouse_middle_pressed";
                break;
            case BuKaYunKeyScanCode.MOUSE_SCROLL_UP:
                normalButtonViewModel.iconFileName = "tcg_mouse_up_normal";
                pressedButtonViewModel.iconFileName = "tcg_mouse_up_pressed";
                break;
            case BuKaYunKeyScanCode.MOUSE_SCROLL_DOWN:
                normalButtonViewModel.iconFileName = "tcg_mouse_down_normal";
                pressedButtonViewModel.iconFileName = "tcg_mouse_down_pressed";
                break;
        }
    }

    private static void setNumberKeyboardInfo(
            BukayunKeyboardData bukayunKeyboardData,
            NormalButtonModel normalButtonModel,
            NormalButtonViewModel normalButtonViewModel,
            NormalButtonViewModel pressedButtonViewModel) {
        normalButtonViewModel.iconFileName = "tcg_normal_btn_normal";
        pressedButtonViewModel.iconFileName = "tcg_normal_btn_pressed";

        int scanCode = bukayunKeyboardData.getScanCode();
        normalButtonModel.key = KeyboardKeyFactory.getTencentKey(scanCode);

//        String textContent = bukayunKeyboardData.getKeyboardDescription();
//
//        StringBuilder stringBuilder = new StringBuilder();
//
//        if (!TextUtils.isEmpty(textContent)) {
//            stringBuilder.append(textContent).append("\r\n");
//        }
//
//        stringBuilder.append(KeyboardContentFactory.getTencentContent(scanCode));

        String textContent = KeyboardContentFactory.getTencentContent(scanCode);
        normalButtonViewModel.textContent = textContent;
        pressedButtonViewModel.textContent = textContent;
    }

    private static void setF1ToF12KeyboardInfo(
            BukayunKeyboardData bukayunKeyboardData,
            NormalButtonModel normalButtonModel,
            NormalButtonViewModel normalButtonViewModel,
            NormalButtonViewModel pressedButtonViewModel) {
        normalButtonViewModel.iconFileName = "tcg_normal_btn_normal";
        pressedButtonViewModel.iconFileName = "tcg_normal_btn_pressed";

        int scanCode = bukayunKeyboardData.getScanCode();
        normalButtonModel.key = KeyboardKeyFactory.getTencentKey(scanCode);

//        String textContent = bukayunKeyboardData.getKeyboardDescription();
//
//        StringBuilder stringBuilder = new StringBuilder();
//
//        if (!TextUtils.isEmpty(textContent)) {
//            stringBuilder.append(textContent).append("\r\n");
//        }
//
//        stringBuilder.append(KeyboardContentFactory.getTencentContent(scanCode));

        String textContent = KeyboardContentFactory.getTencentContent(scanCode);
        normalButtonViewModel.textContent = textContent;
        pressedButtonViewModel.textContent = textContent;
    }

    private static void setLetterKeyboardInfo(
            BukayunKeyboardData bukayunKeyboardData,
            NormalButtonModel normalButtonModel,
            NormalButtonViewModel normalButtonViewModel,
            NormalButtonViewModel pressedButtonViewModel) {
        normalButtonViewModel.iconFileName = "tcg_normal_btn_normal";
        pressedButtonViewModel.iconFileName = "tcg_normal_btn_pressed";

        int scanCode = bukayunKeyboardData.getScanCode();
        normalButtonModel.key = KeyboardKeyFactory.getTencentKey(scanCode);
//        String textContent = bukayunKeyboardData.getKeyboardDescription();
//
//        StringBuilder stringBuilder = new StringBuilder();
//
//        if (!TextUtils.isEmpty(textContent)) {
//            stringBuilder.append(textContent).append("\r\n");
//        }
//
//        stringBuilder.append(KeyboardContentFactory.getTencentContent(scanCode));

        String textContent = KeyboardContentFactory.getTencentContent(scanCode);

        normalButtonViewModel.textContent = textContent;
        pressedButtonViewModel.textContent = textContent;
    }

    private static void setKeyboardInfo(
            BukayunKeyboardData bukayunKeyboardData,
            NormalButtonModel normalButtonModel,
            NormalButtonViewModel normalButtonViewModel,
            NormalButtonViewModel pressedButtonViewModel) {
        normalButtonViewModel.iconFileName = "tcg_normal_btn_normal";
        pressedButtonViewModel.iconFileName = "tcg_normal_btn_pressed";

        int scanCode = bukayunKeyboardData.getScanCode();
        normalButtonModel.key = KeyboardKeyFactory.getTencentKey(scanCode);

//        String textContent = bukayunKeyboardData.getKeyboardDescription();
//
//        StringBuilder stringBuilder = new StringBuilder();
//
//        if (!TextUtils.isEmpty(textContent)) {
//            stringBuilder.append(textContent).append("\r\n");
//        }
//
//        stringBuilder.append(KeyboardContentFactory.getTencentContent(scanCode));
        String textContent = KeyboardContentFactory.getTencentContent(scanCode);

        normalButtonViewModel.textContent = textContent;
        pressedButtonViewModel.textContent = textContent;
    }

    public static BaseButtonModel bukayunRocketToTencentRocket(int screenWidth, int screenHeight, BukayunKeyboardData bukayunKeyboard) {
        int rockType = bukayunKeyboard.getRockType();
        DpadButtonModel dpadButtonModel = new DpadButtonModel();
        if (rockType == 0) {
            dpadButtonModel.initWithKey("dpad_wdsa");
        } else if (rockType == 1) {
            dpadButtonModel.initWithKey("dpad_↑→↓←");
        }

        float leftMarginPercent = (float) (bukayunKeyboard.getLeftMargin() / 100.0D);
        float topMarginPercent = (float) (bukayunKeyboard.getTopMargin() / 100.0D);

        dpadButtonModel.left = EditUtil.pixelPercentString(leftMarginPercent);
        dpadButtonModel.top = EditUtil.pixelPercentString(topMarginPercent);

        float keyboardWidth = (bukayunKeyboard.getWidth() / 100.0f) * screenWidth;
        float keyboardHeight = (bukayunKeyboard.getHeight() / 100.0f) * screenWidth;

        float widthValue = absoluteFloatValue(String.valueOf(Math.round(keyboardWidth)), (float) screenWidth);
        float heightValue = absoluteFloatValue(String.valueOf(Math.round(keyboardHeight)), (float) screenWidth);

        dpadButtonModel.width = String.valueOf(Math.round(widthValue));
        dpadButtonModel.height = String.valueOf(Math.round(heightValue));

        return dpadButtonModel;
    }

    public static float absoluteFloatValue(String str, float value) {
        if (str != null && str.length() >= 1) {
            boolean isPercent = false;
            if (str.endsWith("%")) {
                isPercent = true;
                str = str.substring(0, str.length() - 1);
            }

            float parseFloat = Float.parseFloat(str);
            if (isPercent) {
                parseFloat *= value;
            } else {
                parseFloat = (float) absoluteValue((int) parseFloat);
            }

            if ((double) parseFloat < -1.0E-5) {
                parseFloat += value;
            }

            return parseFloat;
        } else {
            return 0f;
        }
    }

    public static int absoluteValue(int i) {
        return (int) (pixelPerUIPoint * ((float) i));
    }

    /**
     * 腾讯的键盘转成Bukayun的键盘
     */
    public static List<BukayunKeyboardData> tencentToBukayun(String keyboardConfig) {
        List<BaseButtonModel> baseButtonModels = EditFactory.parseJsonCfg(keyboardConfig);
        List<BukayunKeyboardData> bukayunKeyboardDatas = new ArrayList<>();
        BukayunKeyboardData bukayunKeyboardData;
        for (BaseButtonModel baseButtonModel : baseButtonModels) {
            bukayunKeyboardData = new BukayunKeyboardData();
            String key = baseButtonModel.key;
            bukayunKeyboardData.setScanCode(KeyboardKeyFactory.getBukayunKey(key));

            if (key.startsWith("dpad_")) {
                if ("dpad_wdsa".equals(key)) {
                    bukayunKeyboardData.setRockType(0);
                } else if ("dpad_↑→↓←".equals(key)) {
                    bukayunKeyboardData.setRockType(1);
                } else {
                    bukayunKeyboardData.setRockType(1);
                }
                bukayunKeyboardData.setKeyType(2);
            } else {
                bukayunKeyboardData.setKeyType(1);
            }

            String modelWidth = baseButtonModel.width;
            String modelHeight = baseButtonModel.height;
            String modelLeft = baseButtonModel.left;
            String modelTop = baseButtonModel.top;

            int absoluteValueLeft = EditUtil.absoluteValue(modelLeft);
            int absoluteValueTop = EditUtil.absoluteValue(modelTop);

            bukayunKeyboardData.setLeftMargin(absoluteValueLeft * 1.0f / EditUtil.editorParentViewWidth * 100f);
            bukayunKeyboardData.setTopMargin(absoluteValueTop * 1.0f / EditUtil.editorParentViewWidth * 100f);

            float absoluteValueWidth = EditUtil.absoluteFloatValue(modelWidth, EditUtil.editorParentViewWidth);
            bukayunKeyboardData.setWidth(absoluteValueWidth / EditUtil.editorParentViewWidth * 100f);

            float absoluteValueHeight = EditUtil.absoluteFloatValue(modelHeight, EditUtil.editorParentViewWidth);
            bukayunKeyboardData.setHeight(absoluteValueHeight / EditUtil.editorParentViewWidth * 100f);

            bukayunKeyboardData.setRound(true);

            bukayunKeyboardData.setSize(1);
            bukayunKeyboardData.setContinuousFrequency(0.1f);

            if (baseButtonModel.description != null) {
                bukayunKeyboardData.setKeyboardDescription(baseButtonModel.description);
            }

            bukayunKeyboardDatas.add(bukayunKeyboardData);
        }

        return bukayunKeyboardDatas;
    }
}
