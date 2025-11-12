package com.cloudpc.keyboard.model;

public class StickButtonModel extends CompoundButtonModel {

    @Override
    public void initWithKey(String str) {
        this.key = str;
        this.left = "0.45%";
        this.top = "0.35%";
        this.height = "340";
        this.width = "340";
        this.innerRadius = "85";
        this.outerIconName = "tcg_stick_outer_xbox";
        if (str.equals("stick_left")) {
            this.innerNormalIconName = "tcg_stick_left_normal";
            this.innerPressedIconName = "tcg_stick_left_pressed";
        } else if (str.equals("stick_right")) {
            this.innerNormalIconName = "tcg_stick_right_normal";
            this.innerPressedIconName = "tcg_stick_right_pressed";
        }
    }
}
