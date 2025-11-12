package com.antong.keyboard.sa.model;

import com.antong.keyboard.sa.KeyInfo;
import com.antong.keyboard.sa.constants.GameConstants;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class ControllerInfo implements Serializable {
    @SerializedName("keyboard")
    private List<KeyInfo> keyboard;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("_id")
    private String id;

    private int type;

    @SerializedName("game_id")
    private String gameId;

    public List<KeyInfo> getKeyboard() {
        return keyboard;
    }

    public void setKeyboard(List<KeyInfo> keyboard) {
        this.keyboard = keyboard;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public boolean isDefault() {
        return userId.equals(GameConstants.defaultControllerUserId);
    }

    @Override
    public String toString() {
        return new Gson().toJson(this);
    }
}