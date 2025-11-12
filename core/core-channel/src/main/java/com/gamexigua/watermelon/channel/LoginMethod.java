package com.gamexigua.watermelon.channel;


public enum LoginMethod {
    PHONE,
    WEIXIN,
    QQ;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}