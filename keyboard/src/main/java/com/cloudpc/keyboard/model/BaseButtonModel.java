package com.cloudpc.keyboard.model;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

// C0012a
public class BaseButtonModel {
    @SerializedName("height")
    public String height;
    @SerializedName("key")
    public String key;
    @SerializedName("left")
    public String left;
    @SerializedName("top")
    public String top;
    @SerializedName("width")
    public String width;
    @SerializedName("description")
    public String description;

    public void initWithKey(String str) {
    }

    public BaseButtonModel clone() {
        Gson gson = new Gson();
        String jsonObject = gson.toJson(this);
        if (jsonObject != null && jsonObject.length() >= 3) {
            return gson.fromJson(jsonObject, this.getClass());
        } else {
            return null;
        }
    }
}