package com.cloudpc.keyboard.utils;

import android.content.Context;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.model.StickButtonModel;
import com.cloudpc.keyboard.model.TriggerButtonModel;
import com.cloudpc.keyboard.tcrgamepad.button.DpadButton;
import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;
import com.cloudpc.keyboard.tcrgamepad.button.StickButton;
import com.cloudpc.keyboard.tcrgamepad.button.TriggerButton;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public class EditFactory {
    public static final HashMap<String, ButtonInfo> mButtonInfoMap = new HashMap<>();

    static {
        mButtonInfoMap.put("mouse_left", new ButtonInfo("{\"type\": \"mouseleft\",\"down\": true}", "{\"type\": \"mouseleft\",\"down\": false}"));
        mButtonInfoMap.put("mouse_right", new ButtonInfo("{\"type\": \"mouseright\",\"down\": true}", "{\"type\": \"mouseright\",\"down\": false}"));
        mButtonInfoMap.put("mouse_middle", new ButtonInfo("{\"type\": \"mousemiddle\",\"down\": true}", "{\"type\": \"mousemiddle\",\"down\": false}"));
        mButtonInfoMap.put("mouse_scroll_up", new ButtonInfo("{\"type\": \"mousescroll\",\"delta\": 1}", ""));
        mButtonInfoMap.put("mouse_scroll_down", new ButtonInfo("{\"type\": \"mousescroll\",\"delta\": -1}", ""));

        // 键盘按键
        addButtonInfo("keyboard_Esc", 27);
        addButtonInfo("keyboard_F1", 112);
        addButtonInfo("keyboard_F2", 113);
        addButtonInfo("keyboard_F3", 114);
        addButtonInfo("keyboard_F4", 115);
        addButtonInfo("keyboard_F5", 116);
        addButtonInfo("keyboard_F6", 117);
        addButtonInfo("keyboard_F7", 118);
        addButtonInfo("keyboard_F8", 119);
        addButtonInfo("keyboard_F9", 120);
        addButtonInfo("keyboard_F10", 121);
        addButtonInfo("keyboard_F11", 122);
        addButtonInfo("keyboard_F12", 123);
        addButtonInfo("keyboard_`", 192);
        addButtonInfo("keyboard_0", 48);
        addButtonInfo("keyboard_1", 49);
        addButtonInfo("keyboard_2", 50);
        addButtonInfo("keyboard_3", 51);
        addButtonInfo("keyboard_4", 52);
        addButtonInfo("keyboard_5", 53);
        addButtonInfo("keyboard_6", 54);
        addButtonInfo("keyboard_7", 55);
        addButtonInfo("keyboard_8", 56);
        addButtonInfo("keyboard_9", 57);

        // 小键盘
        addButtonInfo("keyboard_0_num", 96);
        addButtonInfo("keyboard_1_num", 97);
        addButtonInfo("keyboard_2_num", 98);
        addButtonInfo("keyboard_3_num", 99);
        addButtonInfo("keyboard_4_num", 100);
        addButtonInfo("keyboard_5_num", 101);
        addButtonInfo("keyboard_6_num", 102);
        addButtonInfo("keyboard_7_num", 103);
        addButtonInfo("keyboard_8_num", 104);
        addButtonInfo("keyboard_9_num", 105);

        addButtonInfo("keyboard_-", 189);
        addButtonInfo("keyboard_+_num", 107);
        addButtonInfo("keyboard_-_num", 109);
        addButtonInfo("keyboard_=", 187);
        addButtonInfo("keyboard_*_number", 106);
        addButtonInfo("keyboard_Delete", 8);
        addButtonInfo("keyboard_Tab", 9);
        addButtonInfo("keyboard_q", 81);
        addButtonInfo("keyboard_w", 87);
        addButtonInfo("keyboard_e", 69);
        addButtonInfo("keyboard_r", 82);
        addButtonInfo("keyboard_t", 84);
        addButtonInfo("keyboard_y", 89);
        addButtonInfo("keyboard_u", 85);
        addButtonInfo("keyboard_i", 73);
        addButtonInfo("keyboard_o", 79);
        addButtonInfo("keyboard_p", 80);
        addButtonInfo("keyboard_[", 219);
        addButtonInfo("keyboard_]", 221);
        addButtonInfo("keyboard_\\", 220);
        addButtonInfo("keyboard_Enter", 13);
        addButtonInfo("keyboard_Enter_num", 13);

        addButtonInfo("keyboard_CapsLock", 20);
        addButtonInfo("keyboard_a", 65);
        addButtonInfo("keyboard_s", 83);
        addButtonInfo("keyboard_d", 68);
        addButtonInfo("keyboard_f", 70);
        addButtonInfo("keyboard_g", 71);
        addButtonInfo("keyboard_h", 72);
        addButtonInfo("keyboard_j", 74);
        addButtonInfo("keyboard_k", 75);
        addButtonInfo("keyboard_l", 76);
        addButtonInfo("keyboard_;", 186);
        addButtonInfo("keyboard_'", 222);
        addButtonInfo("keyboard_Shift", 16);
        addButtonInfo("keyboard_z", 90);
        addButtonInfo("keyboard_x", 88);
        addButtonInfo("keyboard_c", 67);
        addButtonInfo("keyboard_v", 86);
        addButtonInfo("keyboard_b", 66);
        addButtonInfo("keyboard_n", 78);
        addButtonInfo("keyboard_m", 77);
        addButtonInfo("keyboard_,", 188);
        addButtonInfo("keyboard_.", 190);
        addButtonInfo("keyboard_._num", 110);
        addButtonInfo("keyboard_/", 191);
        addButtonInfo("keyboard_/_num", 111);
        addButtonInfo("keyboard_Ctrl", 17);
        addButtonInfo("keyboard_Alt", 18);
        addButtonInfo("keyboard_Space", 32);
        addButtonInfo("keyboard_Win", 91);

        addButtonInfo("keyboard_Alt_R", 165);
        addButtonInfo("keyboard_Ctrl_R", 163);
        addButtonInfo("keyboard_Shift_R", 161);

        addButtonInfo("keyboard_↑", 38);
        addButtonInfo("keyboard_←", 37);
        addButtonInfo("keyboard_↓", 40);
        addButtonInfo("keyboard_→", 39);

        addButtonInfo("keyboard_Ins", 45);
        addButtonInfo("keyboard_Del", 46);
        addButtonInfo("keyboard_PgUp", 33);
        addButtonInfo("keyboard_PaDn", 34);
        addButtonInfo("keyboard_Home", 36);
        addButtonInfo("keyboard_End", 35);

        mButtonInfoMap.put("gamepad_↑", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 1}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 1}", true));
        mButtonInfoMap.put("gamepad_↓", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 2}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 2}", true));
        mButtonInfoMap.put("gamepad_←", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 4}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 4}", true));
        mButtonInfoMap.put("gamepad_→", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 8}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 8}", true));
        mButtonInfoMap.put("gamepad_a", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 4096}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 4096}", true));
        mButtonInfoMap.put("gamepad_b", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 8192}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 8192}", true));
        mButtonInfoMap.put("gamepad_x", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 16384}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 16384}", true));
        mButtonInfoMap.put("gamepad_y", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 32768}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 32768}", true));
        mButtonInfoMap.put("gamepad_lb", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 256}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 256}", true));
        mButtonInfoMap.put("gamepad_rb", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 512}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 512}", true));
        mButtonInfoMap.put("gamepad_l3", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 64}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 64}", true));
        mButtonInfoMap.put("gamepad_r3", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 128}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 128}", true));
        mButtonInfoMap.put("gamepad_start", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 16}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 16}", true));
        mButtonInfoMap.put("gamepad_select", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 32}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 32}", true));
        mButtonInfoMap.put("gamepad_ps4_a", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 4096}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 4096}", true));
        mButtonInfoMap.put("gamepad_ps4_b", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 8192}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 8192}", true));
        mButtonInfoMap.put("gamepad_ps4_x", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 16384}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 16384}", true));
        mButtonInfoMap.put("gamepad_ps4_y", new ButtonInfo("{\"type\": \"gamepadkey\",\"down\": true,\"key\": 32768}", "{\"type\": \"gamepadkey\",\"down\": false,\"key\": 32768}", true));

        mButtonInfoMap.put("dpad_wdsa", new ButtonInfo("", "", DpadButtonModel.class, DpadButton.class, false));
        mButtonInfoMap.put("dpad_↑→↓←", new ButtonInfo("", "", DpadButtonModel.class, DpadButton.class, false));
        mButtonInfoMap.put("dpad_xbox", new ButtonInfo("", "", DpadButtonModel.class, DpadButton.class, true));
        mButtonInfoMap.put("stick_left", new ButtonInfo("", "", StickButtonModel.class, StickButton.class, true));
        mButtonInfoMap.put("stick_right", new ButtonInfo("", "", StickButtonModel.class, StickButton.class, true));
        mButtonInfoMap.put("trigger_lt_max", new ButtonInfo("", "", TriggerButtonModel.class, TriggerButton.class, true));
        mButtonInfoMap.put("trigger_rt_max", new ButtonInfo("", "", TriggerButtonModel.class, TriggerButton.class, true));
    }

    public static ButtonInfo getButtonInfo(String str) {
        if (str == null || str.length() == 0) {
            return null;
        }

        return mButtonInfoMap.get(str);
    }

    public static String getClickInstruction(String str, boolean z) {
        if (str == null || str.length() == 0) {
            return null;
        }

        ButtonInfo buttonInfo = mButtonInfoMap.get(str);

        if (buttonInfo != null) {
            if (z) {
                return buttonInfo.downInstruction;
            } else {
                return buttonInfo.upInstruction;
            }
        }

        return null;
    }

    public static BaseButtonModel createDefaultButtonModel(String str) {
        ButtonInfo buttonInfo = getButtonInfo(str);
        if (buttonInfo == null) {
            return null;
        }
        try {
            BaseButtonModel baseButtonModel = (BaseButtonModel) buttonInfo.modelClass.newInstance();
            baseButtonModel.initWithKey(str);
            return baseButtonModel;
        } catch (IllegalAccessException | InstantiationException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static NormalButtonModel defaultNormalButtonModel(String str, String str2) {
        ButtonInfo buttonInfo = getButtonInfo(str);
        if (buttonInfo == null) {
            return null;
        }
        try {
            NormalButtonModel normalButtonModel = (NormalButtonModel) buttonInfo.modelClass.newInstance();
            normalButtonModel.initWithKey(str, str2);
            return normalButtonModel;
        } catch (IllegalAccessException | InstantiationException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static IBaseButton createButton(Context context, BaseButtonModel baseButtonModel) {
        ButtonInfo buttonInfo = getButtonInfo(baseButtonModel.key);
        IBaseButton iBaseButton = null;
        if (buttonInfo == null) {
//            TLog.w("TCGGamepad", "createButton buttonInfo is null, model.key:" + baseButtonModel.key);
            return null;
        }

        try {

            Class<?>[] clsArr = new Class[2];
            clsArr[0] = Context.class;
            clsArr[1] = baseButtonModel.getClass();

            iBaseButton = (IBaseButton) buttonInfo.buttonClass.getConstructor(clsArr).newInstance(context, baseButtonModel);
        } catch (NoSuchMethodException | IllegalAccessException | InstantiationException | InvocationTargetException e) {
            e.printStackTrace();
        }

        if (iBaseButton == null) {
//            TLog.e("TCGGamepad", "createButton failed, model.key:" + baseButtonModel.key + " buttonInfo:" + buttonInfo.toString());
        } else {
//            TLog.d("TCGGamepad", "createButton button:" + buttonInfo.buttonClass.toString());
        }
        return iBaseButton;
    }

    public static String toJsonCfg(List<BaseButtonModel> list) {
        return new Gson().toJson((Object) list);
    }

    public static List<BaseButtonModel> parseJsonCfg(String str) {
        if (str == null || str.length() == 0) {
            return new ArrayList<>();
        }
        JsonElement parse = new JsonParser().parse(str.trim());
        List<BaseButtonModel> arrayList = new ArrayList<>();
        if (parse.isJsonArray()) {
            Iterator<JsonElement> it = parse.getAsJsonArray().iterator();
            while (it.hasNext()) {
                JsonElement next = it.next();
                BaseButtonModel parseJsonObject = parseJsonObject(next);
                if (parseJsonObject != null) {
                    arrayList.add(parseJsonObject);
                } else {
                    // TLog.w("TCGGamepad", "parseJsonCfg parseJsonObject model is null, jsonObj:" + next.toString());
                }
            }
        } else {
            BaseButtonModel parseJsonObject2 = parseJsonObject(parse);
            if (parseJsonObject2 != null) {
                arrayList.add(parseJsonObject2);
            } else {
                // TLog.w("TCGGamepad", "parseJsonCfg parseJsonObject model is null, allJsonObject:" + parse.toString());
            }
        }
        return arrayList;
    }

    private static BaseButtonModel parseJsonObject(JsonElement jsonElement) {
        if (!jsonElement.isJsonObject()) {
            // TLog.w("TCGGamepad", "parseJsonObject is not isJsonObject, element:" + jsonElement.toString());
            return null;
        }
        JsonObject asJsonObject = jsonElement.getAsJsonObject();
        Gson gson = new Gson();
        if (asJsonObject.get("key") == null) {
//            TLog.w("TCGGamepad", "parseJsonObject key is null, element:" + jsonElement.toString());
            return null;
        }
        ButtonInfo buttonInfo = getButtonInfo(asJsonObject.get("key").getAsString());
        if (buttonInfo == null) {
//            TLog.w("TCGGamepad", "parseJsonObject getButtonInfo is null, element:" + jsonElement.toString());
            return null;
        }
        BaseButtonModel baseButtonModel = (BaseButtonModel) gson.fromJson(asJsonObject, buttonInfo.modelClass);
//        TLog.d("TCGGamepad", "parseJsonObject model:" + buttonInfo.modelClass.toString());
        return baseButtonModel;
    }

    public static boolean isGamepadModel(BaseButtonModel baseButtonModel) {
        ButtonInfo buttonInfo;
        if (baseButtonModel == null || baseButtonModel.key == null || (buttonInfo = getButtonInfo(baseButtonModel.key)) == null) {
            return false;
        }
        // TLog.w("TCGGamepad", "isGamepadModel:" + buttonInfo.modelClass.toString() + " isXboxButton:" + buttonInfo.isXboxButton);
        return buttonInfo.isXboxButton;
    }

    private static void addButtonInfo(String keyName, int keyCode) {
        String downInfo = String.format("{\"type\": \"keyboard\",\"down\": true,\"key\": %d}", keyCode);
        String upInfo = String.format("{\"type\": \"keyboard\",\"down\": false,\"key\": %d}", keyCode);
        mButtonInfoMap.put(keyName, new ButtonInfo(downInfo, upInfo));
    }
}