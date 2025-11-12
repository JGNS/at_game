package com.antong.keyboard.sa.model;

import com.antong.keyboard.sa.KeyInfo;
import com.google.gson.Gson;

public class RoulettePart {

    private final KeyInfo keyInfo;
    private final float startAngle;
    private final float angle;
    private boolean selected;

    public RoulettePart(KeyInfo keyInfo, float startAngle, float angle, boolean selected) {
        this.keyInfo = keyInfo;
        this.startAngle = startAngle;
        this.angle = angle;
        this.selected = selected;
    }

    public RoulettePart(KeyInfo keyInfo, float startAngle, float angle) {
        this.keyInfo = keyInfo;
        this.startAngle = startAngle;
        this.angle = angle;
        this.selected = false;
    }

    public KeyInfo getKeyInfo() {
        return keyInfo;
    }

    public float getStartAngle() {
        return startAngle;
    }

    public float getAngle() {
        return angle;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public String toString() {
        return new Gson().toJson(this);
    }
}