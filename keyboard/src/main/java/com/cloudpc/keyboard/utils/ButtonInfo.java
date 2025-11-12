package com.cloudpc.keyboard.utils;

import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.tcrgamepad.button.NormalButton;

public class ButtonInfo {
    public Class buttonClass;
    public String downInstruction;
    public boolean isXboxButton;
    public Class modelClass;
    public String upInstruction;

    public ButtonInfo(String downInstruction, String upInstruction) {
        this(downInstruction, upInstruction, NormalButtonModel.class, NormalButton.class, false);
    }

    public ButtonInfo(String downInstruction, String upInstruction, boolean isXboxButton) {
        this(downInstruction, upInstruction, NormalButtonModel.class, NormalButton.class, isXboxButton);
    }

    public ButtonInfo(String downInstruction, String upInstruction, Class modelClass, Class buttonClass, boolean isXboxButton) {
        this.downInstruction = downInstruction;
        this.upInstruction = upInstruction;
        this.modelClass = modelClass;
        this.buttonClass = buttonClass;
        this.isXboxButton = isXboxButton;
    }

    public String toString() {
        return "ButtonInfo{+ downInstruction='" + this.downInstruction + '\'' + ", + upInstruction='" + this.upInstruction + '\'' + ", + buttonClass=" + this.buttonClass + ", + modelClass=" + this.modelClass + ", + isXboxButton=" + this.isXboxButton + '}';
    }
}