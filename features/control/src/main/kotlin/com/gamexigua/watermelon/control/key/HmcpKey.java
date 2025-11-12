package com.gamexigua.watermelon.control.key;

public class HmcpKey implements Key {

    public static String Key = "haima";

    @Override
    public int getKeyCode(String key) {
        return 0;
    }

    @Override
    public int getSpecialKeyCode(String key, boolean isLeft) {
        return 0;
    }

    // 针对海马云的key特殊处理
    @Override
    public int getKeyCode(int key) {

        switch (key) {
            case 17:
                return 162;
            case 18:
                return 163;
            case 16:
                return 160;
            case 19:
                return 161;
            case 93:
                return 164;
            case 94:
                return 165;
            case 146:
                return 19;
        }
        return key;
    }
}

