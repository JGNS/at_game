package com.cloudpc.keyboard.model;


import com.google.gson.annotations.SerializedName;

// C0013b
public class CompoundButtonModel extends BaseButtonModel {

    @SerializedName("inner_normal_icon_name")
    public String innerNormalIconName;

    @SerializedName("inner_pressed_icon_name")
    public String innerPressedIconName;

    @SerializedName("inner_radius")
    public String innerRadius;

    @SerializedName("outer_icon_name")
    public String outerIconName;

    public void initWithKey(String str) {
    }

}
