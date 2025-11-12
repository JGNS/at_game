package com.gamexigua.watermelon.control.key;


import com.gamexigua.watermelon.core.base.utils.HmcpSdk;

import java.util.Objects;

public class KeyFactory {
    public static Key getKeyboard() {
        return new KaopuyunKey();
    }

    public static Key getKeyboard(String provider) {
        if (Objects.equals(provider, HmcpSdk.SUPPLIER)) {
            return new HmcpKey();
        } else if (Objects.equals(provider, KaopuyunKey.Key)) {
            return new KaopuyunKey();
        }

        return null;
    }
}
