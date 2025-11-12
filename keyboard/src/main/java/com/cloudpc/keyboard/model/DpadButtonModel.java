package com.cloudpc.keyboard.model;


import com.cloudpc.keyboard.utils.EditFactory;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

// C0014c
public class DpadButtonModel extends CompoundButtonModel {

    @SerializedName("text_color")
    public String textColor;

    @SerializedName("text_size")
    public String textSize = "30";

    @SerializedName("touch_mode")
    public String touchMode = "fixed";

    @SerializedName("button_list")
    public List<NormalButtonModel> buttonList = new ArrayList<>();

    @Override
    public void initWithKey(String key) {
        this.key = key;
        this.left = "0.45%";
        this.top = "0.35%";
        this.width = this.height = "340";
        this.innerRadius = "85";
        this.textSize = "30";
        this.textColor = "#FFFFFF";
        this.touchMode = "fixed";
        this.innerNormalIconName = "tcg_dpad_inner_normal";
        this.innerPressedIconName = "tcg_dpad_inner_pressed";

        List<NormalButtonModel> subList = new ArrayList<>();

        if (key.equals("dpad_wdsa")) {
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_w", "W"));
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_d", "D"));
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_s", "S"));
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_a", "A"));
            this.outerIconName = "tcg_dpad_outer_wdsa";
        } else if (key.equals("dpad_↑→↓←")) {
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_↑", "↑"));
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_→", "→"));
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_↓", "↓"));
            subList.add(EditFactory.defaultNormalButtonModel("keyboard_←", "←"));
            this.outerIconName = "tcg_dpad_outer_updown";
        } else if (key.equals("dpad_xbox")) {
            subList.add(EditFactory.defaultNormalButtonModel("gamepad_↑", "↑"));
            subList.add(EditFactory.defaultNormalButtonModel("gamepad_→", "→"));
            subList.add(EditFactory.defaultNormalButtonModel("gamepad_↓", "↓"));
            subList.add(EditFactory.defaultNormalButtonModel("gamepad_←", "←"));
            this.innerRadius = "70";
            this.outerIconName = "tcg_dpad_outer_xbox";
            this.innerNormalIconName = "tcg_dpad_inner_xbox_normal";
            this.innerPressedIconName = "tcg_dpad_inner_xbox_pressed";
        }

        this.buttonList = subList;
    }
}
