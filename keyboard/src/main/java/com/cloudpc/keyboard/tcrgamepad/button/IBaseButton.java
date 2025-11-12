package com.cloudpc.keyboard.tcrgamepad.button;

public interface IBaseButton {

    void layoutView(int left, int top, int suggestedWidth, int suggestedHeight);

    void setOnInstructionListener(IBaseButton.OnInstructionListener onInstructionListener);

    public enum ButtonStatus {
        NORMAL,
        PRESSED
    }

    public enum ClickMode {
        NORMAL("0"),
        INSTANT("1"),
        HOLD("2");

        // f75a
        public String name;

        ClickMode(String name) {
            this.name = name;
        }

        // m65a
        public String getName() {
            return this.name;
        }
    }

    interface OnInstructionListener {
        void onSend(String var1);
    }
}
