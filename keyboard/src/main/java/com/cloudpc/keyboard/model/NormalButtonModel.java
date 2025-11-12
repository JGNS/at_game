package com.cloudpc.keyboard.model;


import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;
import com.google.gson.annotations.SerializedName;

// C0015d
public class NormalButtonModel extends BaseButtonModel {

    @SerializedName("click_mode")
    public String clickMode = IBaseButton.ClickMode.NORMAL.getName();

    @SerializedName("normal_view")
    public NormalButtonViewModel normalViewModel = new NormalButtonViewModel();

    @SerializedName("pressed_view")
    public NormalButtonViewModel pressedViewModel = new NormalButtonViewModel();

    @Override
    public void initWithKey(String key) {
        initWithKey(key, "");
    }

    public void initWithKey(String key, String textContent) {
        this.key = key;
        this.left = "0.45%";
        this.top = "0.3%";
        this.width = "110";
        this.height = "110";

        NormalButtonViewModel normalButtonViewModel = this.normalViewModel;
        normalButtonViewModel.textContent = textContent;
        normalButtonViewModel.textSize = "30";
        normalButtonViewModel.textColor = "#FFFFFF";
        this.pressedViewModel.textColor = "#2684FF";
        this.pressedViewModel.textContent = textContent;

        if (key.equals("gamepad_select")) {
            this.width = "130";
            this.height = "60";
            this.normalViewModel.iconFileName = "tcg_gamepad_select_normal";
            this.pressedViewModel.iconFileName = "tcg_gamepad_select_pressed";
        } else if (key.equals("gamepad_start")) {
            this.width = "130";
            this.height = "60";
            this.normalViewModel.iconFileName = "tcg_gamepad_start_normal";
            this.pressedViewModel.iconFileName = "tcg_gamepad_start_pressed";
        } else if (key.equals("gamepad_ps4_x")) {
            this.normalViewModel.iconFileName = "tcg_ps4_x_normal";
            this.pressedViewModel.iconFileName = "tcg_ps4_x_pressed";
        } else if (key.equals("gamepad_ps4_y")) {
            this.normalViewModel.iconFileName = "tcg_ps4_y_normal";
            this.pressedViewModel.iconFileName = "tcg_ps4_y_pressed";
        } else if (key.equals("gamepad_ps4_a")) {
            this.normalViewModel.iconFileName = "tcg_ps4_a_normal";
            this.pressedViewModel.iconFileName = "tcg_ps4_a_pressed";
        } else if (key.equals("gamepad_ps4_b")) {
            this.normalViewModel.iconFileName = "tcg_ps4_b_normal";
            this.pressedViewModel.iconFileName = "tcg_ps4_b_pressed";
        } else if (key.indexOf("keyboard_") == 0 || key.indexOf("gamepad_") == 0) {
            this.normalViewModel.iconFileName = "tcg_normal_btn_normal";
            this.pressedViewModel.iconFileName = "tcg_normal_btn_pressed";
        } else if (key.equals("mouse_left")) {
            this.normalViewModel.iconFileName = "tcg_mouse_left_normal";
            this.pressedViewModel.iconFileName = "tcg_mouse_left_pressed";
        } else if (key.equals("mouse_right")) {
            this.normalViewModel.iconFileName = "tcg_mouse_right_normal";
            this.pressedViewModel.iconFileName = "tcg_mouse_right_pressed";
        } else if (key.equals("mouse_middle")) {
            this.normalViewModel.iconFileName = "tcg_mouse_middle_normal";
            this.pressedViewModel.iconFileName = "tcg_mouse_middle_pressed";
        } else if (key.equals("mouse_scroll_up")) {
            this.normalViewModel.iconFileName = "tcg_mouse_up_normal";
            this.pressedViewModel.iconFileName = "tcg_mouse_up_pressed";
        } else if (key.equals("mouse_scroll_down")) {
            this.normalViewModel.iconFileName = "tcg_mouse_down_normal";
            this.pressedViewModel.iconFileName = "tcg_mouse_down_pressed";
        }
    }
}
