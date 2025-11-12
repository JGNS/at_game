package com.cloudpc.keyboard.model;

import com.google.gson.annotations.SerializedName;

// C0016e
public class NormalButtonViewModel extends BaseButtonModel {

    @SerializedName("bgcolor")
    public String bgColor;

    @SerializedName("icon_name")
    public String iconFileName;

    @SerializedName("text_color")
    public String textColor;

    @SerializedName("text_content")
    public String textContent;

    @SerializedName("text_size")
    public String textSize = "30";
}
