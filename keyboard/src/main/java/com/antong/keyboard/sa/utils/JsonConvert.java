package com.antong.keyboard.sa.utils;

import android.util.Log;

import com.antong.keyboard.sa.KeyInfo;
import com.antong.keyboard.sa.constants.KeyType;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonConvert {
    /**
     * 将键码字符串转换为inputOp
     * 使用项目自定义的键码映射协议（非标准键码）
     */
    private static int convertKeyCodeToInputOp(String keyCode) {
        switch (keyCode) {
            // ========== 字母键（A-Z 映射到 0-25）==========
            case "KeyA":
                return 0;
            case "KeyB":
                return 1;
            case "KeyC":
                return 2;
            case "KeyD":
                return 3;
            case "KeyE":
                return 4;
            case "KeyF":
                return 5;
            case "KeyG":
                return 6;
            case "KeyH":
                return 7;
            case "KeyI":
                return 8;
            case "KeyJ":
                return 9;
            case "KeyK":
                return 10;
            case "KeyL":
                return 11;
            case "KeyM":
                return 12;
            case "KeyN":
                return 13;
            case "KeyO":
                return 14;
            case "KeyP":
                return 15;
            case "KeyQ":
                return 16;
            case "KeyR":
                return 17;
            case "KeyS":
                return 18;
            case "KeyT":
                return 19;
            case "KeyU":
                return 20;
            case "KeyV":
                return 21;
            case "KeyW":
                return 22;
            case "KeyX":
                return 23;
            case "KeyY":
                return 24;
            case "KeyZ":
                return 25;
            
            // ========== 数字键（0-9 映射到 26-35）==========
            case "Digit0":
                return 26;
            case "Digit1":
                return 27;
            case "Digit2":
                return 28;
            case "Digit3":
                return 29;
            case "Digit4":
                return 30;
            case "Digit5":
                return 31;
            case "Digit6":
                return 32;
            case "Digit7":
                return 33;
            case "Digit8":
                return 34;
            case "Digit9":
                return 35;
            
            // ========== 特殊符号键 ==========
            case "Backquote":
                return 36;
            case "AsciiTiled":
                return 37;
            case "Exclam":
                return 38;
            case "At":
                return 39;
            case "NUMBER_SIGN":
                return 40;
            case "Dollar":
                return 41;
            case "Percent":
                return 42;
            case "AsciiCircum":
                return 43;
            case "Ampersand":
                return 44;
            case "Asterisk":
                return 45;
            case "ParentLeft":
                return 46;
            case "ParentRight":
                return 47;
            case "Minus":
                return 48;
            case "UnderScore":
                return 49;
            case "Plus":
                return 50;
            case "Equal":
                return 51;
            case "BraceLeft":
                return 52;
            case "BraceRight":
                return 53;
            case "BracketLeft":
                return 54;
            case "BracketRight":
                return 55;
            case "Bar":
                return 56;
            case "Backslash":
                return 57;
            case "Semicolon":
                return 58;
            case "Colon":
                return 59;
            case "Quote":
                return 60;
            case "QuoteDBL":
                return 61;
            case "Less":
                return 62;
            case "Comma":
                return 63;
            case "Greater":
                return 64;
            case "Period":
                return 65;
            case "Question":
                return 66;
            case "Slash":
                return 67;
            case "Divide":
                return 68;
            case "Multiply":
                return 69;
            case "Add":
                return 70;
            case "Subtract":
                return 71;
            case "Deciml":
                return 72;
            
            // ========== F功能键（F1-F12 映射到 73-84）==========
            case "F1":
                return 73;
            case "F2":
                return 74;
            case "F3":
                return 75;
            case "F4":
                return 76;
            case "F5":
                return 77;
            case "F6":
                return 78;
            case "F7":
                return 79;
            case "F8":
                return 80;
            case "F9":
                return 81;
            case "F10":
                return 82;
            case "F11":
                return 83;
            case "F12":
                return 84;
            
            // ========== 功能键 ==========
            case "Enter":
                return 85;
            case "Cancel":
                return 86;
            case "Backspace":
                return 87;
            case "Tab":
                return 88;
            case "Clear":
                return 89;
            case "Return":
                return 90;
            
            // ========== 修饰键 ==========
            case "Alt":
            case "AltLeft":
                return 92;
            case "AltRight":
                return 93;
            case "Shift":
                return 94;
            case "ShiftLeft":
                return 95;
            case "ShiftRight":
                return 96;
            case "Control":
            case "Ctrl":
                return 97;
            case "ControlLeft":
                return 98;
            case "CcontrolRight":
                return 99;
            
            // ========== Windows/Meta/Menu键 ==========
            case "Win":
                return 100;
            case "WinLeft":
                return 101;
            case "WinRight":
                return 102;
            case "Menu":
                return 103;
            case "MenuLeft":
                return 104;
            case "MenuRight":
                return 105;

            // ========== 其他功能键 ==========
            case "Pause":
                return 106;
            case "CapsLock":
                return 107;
            case "Kana":
                return 108;
            case "Hangul":
                return 109;
            case "Junja":
                return 110;
            case "Final":
                return 111;
            case "Hanja":
            case "Kanji":
                return 112;
            case "Escape":
                return 114;
            case "Convert":
                return 115;
            case "Space":
                return 116;
            case "Prior":
                return 117;
            case "Next":
                return 118;
            case "End":
                return 119;
            case "Home":
                return 120;

            // ========== 方向键 ==========
            case "ArrowLeft":
            case "Left":
                return 121;
            case "ArrowUp":
            case "Up":
                return 122;
            case "ArrowRight":
            case "Right":
                return 123;
            case "ArrowDown":
            case "Down":
                return 124;

            // ========== 其他键 ==========
            case "Select":
                return 125;
            case "Print":
                return 126;
            case "Execute":
                return 127;
            case "Snapshot":
                return 128;
            case "Insert":
                return 129;
            case "Delete":
                return 130;
            case "Help":
                return 131;
            case "Sleep":
                return 132;
            case "Separator":
                return 133;

            // ========== 小键盘数字键 ==========
            case "Numpad0":
                return 134;
            case "Numpad1":
                return 135;
            case "Numpad2":
                return 136;
            case "Numpad3":
                return 137;
            case "Numpad4":
                return 138;
            case "Numpad5":
                return 139;
            case "Numpad6":
                return 140;
            case "Numpad7":
                return 141;
            case "Numpad8":
                return 142;
            case "Numpad9":
                return 143;

            // ========== 媒体和系统键 ==========
            case "Mute":
                return 144;
            case "Shortcut":
                return 145;
            case "Option":
                return 146;
            case "PageDown":
                return 147;
            case "PageUp":
                return 148;
            case "ScrollLock":
                return 149;
            case "NumLock":
                return 150;
            case "VolumeDown":
                return 151;
            case "VolumeUp":
                return 152;
            case "NumpadEnter":
                return 153;
            case "Command":
                return 154;
            case "Apps":
                return 155;

            // ========== Super/Hyper/Meta键 ==========
            case "Super":
                return 156;
            case "SuperLeft":
                return 157;
            case "SuperRight":
                return 158;
            case "Hyper":
                return 159;
            case "HyperLeft":
                return 160;
            case "HyperRight":
                return 161;
            case "Meta":
                return 162;
            case "MetaLeft":
                return 163;
            case "MetaRight":
                return 164;

            // ========== 特殊组合键 ==========
            case "CtrlAltDel":
                return 165;
            case "LockScreen":
                return 166;
            
            // ========== 鼠标按键 ==========
            // 直接使用云端协议的枚举值（HMOneInputOPData_InputOP）
            case "MouseLeft":
                return 512;  // HMOneInputOPData_InputOP_OpMouseButtonLeft
            case "MouseRight":
                return 514;  // HMOneInputOPData_InputOP_OpMouseButtonRight
            case "MouseMiddle":
                return 513;  // HMOneInputOPData_InputOP_OpMouseButtonMiddle
            
            default:
                // 未定义的键码，返回-1
                Log.w("JsonConvert", "未知的键码: " + keyCode);
                return -1;
        }
    }

    /**
     * 解析摇杆的多方向映射
     * 
     * 【重要概念说明】摇杆类型区分：
     * 
     * 1. 模拟摇杆（ROCKER_LEFT / ROCKER_RIGHT）：
     *    - 类似Xbox/PS手柄的左右摇杆，使用 onRockerMove() 方法
     *    - 传递连续的浮点值 (moveX, moveY)，范围 -1.0 ~ 1.0
     *    - 这两个值本身就包含了360度的方向信息和强度信息
     *    - 不需要区分离散的8个方向，因为它们是模拟量输入
     *    - 示例：moveX=0.707, moveY=-0.707 表示右上角45度方向
     * 
     * 2. 方向摇杆（ROCKER_ARROW / ROCKER_LETTER / KEY_JOYSTICK）：
     *    - 类似键盘方向键，使用 onRockerDirection() 方法
     *    - 传递离散的方向枚举：UP/DOWN/LEFT/RIGHT等8个方向
     *    - 需要区分多方向，因为它们是数字量输入
     *    - 这个方法用于解析方向摇杆的多方向映射配置
     */
    private static void parseMappings(KeyInfo keyInfo, JsonObject mappings) {
        Map<String, Integer> directionMap = new HashMap<>();
        
        // 解析四个方向
        String[] directions = {"up", "down", "left", "right"};
        for (String dir : directions) {
            if (mappings.has(dir)) {
                JsonObject dirObj = mappings.getAsJsonObject(dir);
                if (dirObj.has("target")) {
                    JsonObject target = dirObj.getAsJsonObject("target");
                if (target.has("code")) {
                    String code = target.get("code").getAsString();
                        int inputOp = convertKeyCodeToInputOp(code);
                        directionMap.put(dir, inputOp);
                        
                        // 保持向后兼容：将up方向的映射同时设置为默认的keyCode和inputOp
                        if ("up".equals(dir)) {
                    keyInfo.setKeyCode(code);
                            keyInfo.setInputOp(inputOp);
                        }
                    }
                }
            }
        }
        
        // 如果有方向映射，设置到KeyInfo
        if (!directionMap.isEmpty()) {
            keyInfo.setDirectionMappings(directionMap);
        }
    }

    /**
     * 解析单个映射
     */
    private static void parseMapping(KeyInfo keyInfo, JsonObject mapping) {
        // 检查映射类型
        String mappingType = mapping.has("type") ? mapping.get("type").getAsString() : "keyboard";
        
        if (mapping.has("target")) {
            JsonObject target = mapping.getAsJsonObject("target");

            if ("mouse".equals(mappingType)) {
                // 处理鼠标类型映射
                if (target.has("button")) {
                    String button = target.get("button").getAsString(); // "left", "right", "middle"
                    keyInfo.setMouseButton(button);
                    
                    // 根据按钮类型设置inputOp（复用原有的鼠标键码）
                    switch (button) {
                        case "left":
                            keyInfo.setInputOp(convertKeyCodeToInputOp("MouseLeft"));
                            break;
                        case "right":
                            keyInfo.setInputOp(convertKeyCodeToInputOp("MouseRight"));
                            break;
                        case "middle":
                            keyInfo.setInputOp(convertKeyCodeToInputOp("MouseMiddle"));
                            break;
                    }
                }
            } else {
                // 处理键盘类型映射
            if (target.has("code")) {
                String code = target.get("code").getAsString();
                keyInfo.setKeyCode(code);
                keyInfo.setInputOp(convertKeyCodeToInputOp(code));
            } else if (target.has("codes")) {
                com.google.gson.JsonArray codes = target.getAsJsonArray("codes");
                List<String> codeList = new ArrayList<>();
                for (int i = 0; i < codes.size(); i++) {
                    codeList.add(codes.get(i).getAsString());
                }
                keyInfo.setKeyCodes(codeList);
                if (!codeList.isEmpty()) {
                    keyInfo.setInputOp(convertKeyCodeToInputOp(codeList.get(0)));
                    }
                }
            }
        }
    }

    /**
     * 解析尺寸值（支持vw、vh、px等单位）
     */
    private static int parseSizeValue(String value, int baseSize, boolean isWidth) {
        if (value == null || value.isEmpty()) {
            return 0;
        }

        try {
            if (value.endsWith("vw")) {
                // vw相对于屏幕宽度的百分比
                float percent = Float.parseFloat(value.substring(0, value.length() - 2));
                return (int) (baseSize * percent / 100f);
            } else if (value.endsWith("vh")) {
                // vh相对于屏幕高度的百分比
                float percent = Float.parseFloat(value.substring(0, value.length() - 2));
                return (int) (baseSize * percent / 100f);
            } else if (value.endsWith("px")) {
                // 直接使用像素值
                return Integer.parseInt(value.substring(0, value.length() - 2));
            } else if (value.endsWith("%")) {
                // 百分比
                float percent = Float.parseFloat(value.substring(0, value.length() - 1));
                return (int) (baseSize * percent / 100f);
            } else {
                // 默认按像素处理
                return Integer.parseInt(value);
            }
        } catch (NumberFormatException e) {
            Log.e("JsonConvert", "解析尺寸值出错: " + value, e);
            return 0;
        }
    }

    /**
     * 解析单个控件项
     */
    public static KeyInfo parseControlItem(JsonObject control, int screenWidth, int screenHeight) {
        try {
            KeyInfo keyInfo = new KeyInfo();

            // 解析type和label
            String type = control.has("type") ? control.get("type").getAsString() : "";
            String label = control.has("label") ? control.get("label").getAsString() : "";

            // 首先解析size（宽度和高度）
            int width = 0;
            int height = 0;
            
            if (control.has("size")) {
                JsonObject size = control.getAsJsonObject("size");

                // 检查是否有aspectRatio
                if (size.has("aspectRatio")) {
                    String aspectRatio = size.get("aspectRatio").getAsString();
                    String[] parts = aspectRatio.split("/");
                    float aspectRatioValue = Float.parseFloat(parts[0]) / Float.parseFloat(parts[1]);
                    
                    if (size.has("width")) {
                        width = parseSizeValue(size.get("width").getAsString(), screenWidth, true);
                        height = (int) (width / aspectRatioValue);
                } else if (size.has("height")) {
                    height = parseSizeValue(size.get("height").getAsString(), screenHeight, false);
                        width = (int) (height * aspectRatioValue);
                    }
                } else {
                    // 直接解析width和height
                    if (size.has("width")) {
                        width = parseSizeValue(size.get("width").getAsString(), screenWidth, true);
                    }
                    if (size.has("height")) {
                        height = parseSizeValue(size.get("height").getAsString(), screenHeight, false);
                    }
                }
            }

            keyInfo.setWidth(width);
            keyInfo.setHeight(height);

            // 然后解析position（使用已计算的宽高）
            if (control.has("position")) {
                JsonObject position = control.getAsJsonObject("position");
                int left = 0;
                int top = 0;
                
                // 检查anchor属性
                String anchor = "top-left";  // 默认锚点
                if (position.has("anchor")) {
                    anchor = position.get("anchor").getAsString();
                }
                
                // 根据不同的锚点类型计算位置
                if (position.has("left")) {
                    left = parseSizeValue(position.get("left").getAsString(), screenWidth, true);
                } else if (position.has("right")) {
                    int right = parseSizeValue(position.get("right").getAsString(), screenWidth, true);
                    left = screenWidth - right - width;
                }

                if (position.has("top")) {
                    top = parseSizeValue(position.get("top").getAsString(), screenHeight, false);
                } else if (position.has("bottom")) {
                    int bottom = parseSizeValue(position.get("bottom").getAsString(), screenHeight, false);
                    top = screenHeight - bottom - height;
                }

                keyInfo.setLeft(left);
                keyInfo.setTop(top);
            }

            // 解析样式信息
            int opacity = 85;  // 默认透明度
            float scale = 1.0f;  // 默认View缩放倍数
            if (control.has("style")) {
                JsonObject style = control.getAsJsonObject("style");

                if (style.has("opacity")) {
                    opacity = (int) (style.get("opacity").getAsFloat() * 100);
                }
                
                // 解析View整体缩放倍数
                if (style.has("scale")) {
                    scale = style.get("scale").getAsFloat();
                }

                // 解析背景图片
                if (style.has("backgroundImage")) {
                    keyInfo.setBackgroundImage(style.get("backgroundImage").getAsString());
                }
                if (style.has("backgroundImagePressed")) {
                    keyInfo.setBackgroundImagePressed(style.get("backgroundImagePressed").getAsString());
                }

                // 摇杆相关图片
                if (style.has("zoneBackgroundImage")) {
                    keyInfo.setZoneBackgroundImage(style.get("zoneBackgroundImage").getAsString());
                }
                if (style.has("stickBackgroundImage")) {
                    keyInfo.setStickBackgroundImage(style.get("stickBackgroundImage").getAsString());
                }
                if (style.has("stickBackgroundImageActive")) {
                    keyInfo.setStickBackgroundImageActive(style.get("stickBackgroundImageActive").getAsString());
                }
                if (style.has("showLabel")) {
                    if (style.get("showLabel").getAsBoolean()){
                        keyInfo.setText(label);
                    }
                }else {
                    keyInfo.setText(label);
                }
            }
            
            // 应用scale到宽高
            if (scale != 1.0f) {
                width = (int) (width * scale);
                height = (int) (height * scale);
                keyInfo.setWidth(width);
                keyInfo.setHeight(height);
            }
            keyInfo.setScale(scale);

            keyInfo.setOpacity(opacity);
            keyInfo.setZoom(70);  // 默认缩放
            keyInfo.setClick(0);   // 默认点击模式

            // 解析映射信息并转换为inputOp
            if (control.has("mapping")) {
                JsonObject mapping = control.getAsJsonObject("mapping");
                parseMapping(keyInfo, mapping);
            } else if (control.has("mappings")) {
                // 摇杆的多方向映射
                JsonObject mappings = control.getAsJsonObject("mappings");
                parseMappings(keyInfo, mappings);
            }

            // 转换类型
            if ("button".equals(type)) {
                keyInfo.setType(KeyType.KEY_BUTTON);
            } else if ("joystick".equals(type)) {
                keyInfo.setType(KeyType.KEY_JOYSTICK);
            } else if ("mouse_click".equals(type)) {
                keyInfo.setType(KeyType.KEY_MOUSE_CLICK);
            } else {
                keyInfo.setType(type);
            }

            return keyInfo;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
