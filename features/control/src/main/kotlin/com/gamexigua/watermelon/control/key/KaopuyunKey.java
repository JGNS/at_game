package com.gamexigua.watermelon.control.key;

import java.util.ArrayList;
import java.util.List;

public class KaopuyunKey implements Key {

    public static String Key = "kaopu";

    // 数字
    List<String> numberList = new ArrayList<>();

    // 字母
    List<String> letterList = new ArrayList<>();

    // 特殊按键
    List<String> specialList = new ArrayList<>();

    public KaopuyunKey() {
        // 数字0-9
        for (int number = 48; number <= 57; number++) {
            numberList.add(String.valueOf(number));
        }

        // 字母 a-z 65-90
        for (int letter = 65; letter <= 90; letter++) {
            letterList.add(String.valueOf(letter));
        }

        // F1-F12
        for (int letter = 112; letter <= 123; letter++) {
            letterList.add(String.valueOf(letter));
        }

        // 数字键 0 - 9
        for (int letter = 96; letter <= 105; letter++) {
            letterList.add(String.valueOf(letter));
        }

        // 非字母和数字的按键

        // 上下左右
        specialList.add("37");
        specialList.add("38");
        specialList.add("39");
        specialList.add("40");

        // tab
        specialList.add("9");
        // Backspace
        specialList.add("8");
        // esc
        specialList.add("27");
        // enter
        specialList.add("13");
        // Caps Lock
        specialList.add("20");
        // space
        specialList.add("32");
        // Page Up
        specialList.add("33");
        // Page Down
        specialList.add("34");
        // End
        specialList.add("35");
        // Home
        specialList.add("36");

        // 数字键盘上的*键
        specialList.add("106");
        // 数字键盘上的+键
        specialList.add("107");
        // 108 Separator 键
        specialList.add("108");
        // 109 数字键盘上的-键
        specialList.add("109");
        // 110 数字键盘上的.键
        specialList.add("110");

        // 111 数字键盘上的/键
        specialList.add("111");

        // 144 Num Lock 键
        specialList.add("144");

        // 186 ;(分号)
        specialList.add("186");

        // 187 ‘=键
        specialList.add("187");
        // 188 ,键(逗号)
        specialList.add("188");
        // 189 -键(减号)
        specialList.add("189");
        // 190 .键(句号)
        specialList.add("190");
        // 191 /键
        specialList.add("191");
        // 192 `键(Esc 下面)
        specialList.add("192");
        // 219 [键
        specialList.add("219");
        // 220 \键
        specialList.add("220");
        // 221 ]键
        specialList.add("221");
        // 222 ‘键(引号)
        specialList.add("222");
    }

    @Override
    public int getKeyCode(String key) {
        if (numberList.contains(key) || letterList.contains(key)) {
            return Integer.parseInt(key);
        }
        // 非数字和字母的按键
        if (specialList.contains(key)) {
            return Integer.parseInt(key);
        }

        // shift ctrl alt 默认都用左边的
        switch (key) {
            // shift
            case "16":
                return 0xA0;
            // ctrl
            case "17":
                return 0xA2;
            case "18":
                return 0xA3;
            case "19":
                return 0xA1;
            // alt
            case "93":
                return 0xA4;
            case "94":
                return 0xA5;
        }

        return -1;
    }

    @Override
    public int getSpecialKeyCode(String key, boolean isLeft) {
        switch (key) {
            // shift
            case "16":
                if (isLeft) {
                    return 0xA0;
                } else {
                    return 0xA1;
                }
                // ctrl
            case "17":
                if (isLeft) {
                    return 0xA2;
                } else {
                    return 0xA3;
                }

                // alt
            case "93":
                if (isLeft) {
                    return 0xA4;
                } else {
                    return 0xA5;
                }
        }

        return -1;
    }

    @Override
    public int getKeyCode(int key) {
        return 0;
    }
}
