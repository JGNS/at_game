package com.cloudpc.keyboard.model;

import com.google.gson.annotations.SerializedName;

public class TriggerButtonModel extends NormalButtonModel {
    @SerializedName("damper_step")
    public String damperStep;

    @SerializedName("max_value")
    public String maxValue;

    /* renamed from: j */
    public String f45j;

    public void initWithKey(String key) {
        initWithKey(key, "");
    }

    @Override
    public void initWithKey(String key, String textContent) {
        super.initWithKey(key, textContent);
        this.maxValue = "255";
        this.damperStep = "1.0";
        this.normalViewModel.iconFileName = "tcg_normal_btn_normal";
        this.pressedViewModel.iconFileName = "tcg_normal_btn_pressed";
    }
}
