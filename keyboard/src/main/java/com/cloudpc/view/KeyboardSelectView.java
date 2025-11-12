package com.cloudpc.view;

import android.content.Context;
import android.graphics.Color;
import android.widget.RelativeLayout;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;
import com.cloudpc.keyboard.tcrgamepad.button.NormalButton;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;
import com.gamexigua.watermelon.keyboard.R;

import java.util.ArrayList;
import java.util.List;

public class KeyboardSelectView extends ButtonSelectView {

    private List<NormalButton> mButtonList;
    private List<BaseButtonModel> mModelList;

    public KeyboardSelectView(Context context) {
        super(context);
        setBackgroundColor(Color.parseColor("#FF232837"));
    }

    @Override
    protected LayoutParams layoutParams() {
        LayoutParams layoutParams = new LayoutParams(LayoutParams.MATCH_PARENT, EditUtil.absoluteValue(445));
        layoutParams.addRule(RelativeLayout.ALIGN_PARENT_LEFT, 1);
        layoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, 1);
        return layoutParams;
    }

    protected void initAllSubButtonView(Context context) {
        this.mModelList = new ArrayList<>();
        // 第一排
        createSubButtonModel("keyboard_Esc", "Esc", 21, 21, 90, 59);
        createSubButtonModel("keyboard_F1", "F1", 121, 21, 90, 59);
        createSubButtonModel("keyboard_F2", "F2", 220, 21, 90, 59);
        createSubButtonModel("keyboard_F3", "F3", 319, 21, 90, 59);
        createSubButtonModel("keyboard_F4", "F4", 419, 21, 90, 59);
        createSubButtonModel("keyboard_F5", "F5", 518, 21, 90, 59);
        createSubButtonModel("keyboard_F6", "F6", 617, 21, 90, 59);
        createSubButtonModel("keyboard_F7", "F7", 716, 21, 90, 59);
        createSubButtonModel("keyboard_F8", "F8", 816, 21, 90, 59);
        createSubButtonModel("keyboard_F9", "F9", 915, 21, 90, 59);
        createSubButtonModel("keyboard_F10", "F10", 1014, 21, 90, 59);
        createSubButtonModel("keyboard_F11", "F11", 1114, 21, 90, 59);
        createSubButtonModel("keyboard_F12", "F12", 1213, 21, 90, 59);
        createSubButtonModel("keyboard_Ins", "Ins", 1312, 21, 90, 59);
        createSubButtonModel("keyboard_Del", "Del", 1412, 21, 90, 59);
        createSubButtonModel("keyboard_PgUp", "PgUp", 1511, 21, 90, 59);
        createSubButtonModel("keyboard_PaDn", "PaDn", 1610, 21, 90, 59);
        createSubButtonModel("keyboard_Home", "Home", 1709, 21, 90, 59);
        createSubButtonModel("keyboard_End", "End", 1809, 21, 90, 59);

        // 第二排
        createSubButtonModel("keyboard_`", "`", 21, 90, 90, 59);
        createSubButtonModel("keyboard_1", "1", 121, 90, 90, 59);
        createSubButtonModel("keyboard_2", "2", 220, 90, 90, 59);
        createSubButtonModel("keyboard_3", "3", 319, 90, 90, 59);
        createSubButtonModel("keyboard_4", "4", 419, 90, 90, 59);
        createSubButtonModel("keyboard_5", "5", 518, 90, 90, 59);
        createSubButtonModel("keyboard_6", "6", 617, 90, 90, 59);
        createSubButtonModel("keyboard_7", "7", 716, 90, 90, 59);
        createSubButtonModel("keyboard_8", "8", 816, 90, 90, 59);
        createSubButtonModel("keyboard_9", "9", 915, 90, 90, 59);
        createSubButtonModel("keyboard_0", "0", 1014, 90, 90, 59);
        createSubButtonModel("keyboard_-", "-", 1114, 90, 90, 59);
        createSubButtonModel("keyboard_=", "=", 1213, 90, 90, 59);
        createSubButtonModel("keyboard_Delete", "Delete", 1312, 90, 189, 59);
        createSubButtonModel("keyboard_/_num", "/", 1511, 90, 90, 59);
        createSubButtonModel("keyboard_*_number", "*", 1610, 90, 90, 59);
        createSubButtonModel("keyboard_-_num", "-", 1710, 90, 90, 59);
        createSubButtonModel("keyboard_+_num", "+", 1809, 90, 90, 125);

        // 第三排
        createSubButtonModel("keyboard_Tab", "Tab", 21, 158, 156, 59);
        createSubButtonModel("keyboard_q", "Q", 187, 158, 90, 59);
        createSubButtonModel("keyboard_w", "W", 286, 158, 90, 59);
        createSubButtonModel("keyboard_e", "E", 385, 158, 90, 59);
        createSubButtonModel("keyboard_r", "R", 485, 158, 90, 59);
        createSubButtonModel("keyboard_t", "T", 584, 158, 90, 59);
        createSubButtonModel("keyboard_y", "Y", 683, 158, 90, 59);
        createSubButtonModel("keyboard_u", "U", 783, 158, 90, 59);
        createSubButtonModel("keyboard_i", "I", 882, 158, 90, 59);
        createSubButtonModel("keyboard_o", "O", 981, 158, 90, 59);
        createSubButtonModel("keyboard_p", "P", 1081, 158, 90, 59);
        createSubButtonModel("keyboard_[", "[", 1180, 158, 90, 59);
        createSubButtonModel("keyboard_]", "]", 1279, 158, 90, 59);
        createSubButtonModel("keyboard_\\", "\\", 1379, 158, 123, 59);
        createSubButtonModel("keyboard_1_num", "1", 1511, 158, 90, 59);
        createSubButtonModel("keyboard_2_num", "2", 1610, 158, 90, 59);
        createSubButtonModel("keyboard_3_num", "3", 1710, 158, 90, 59);


        // 第四排
        createSubButtonModel("keyboard_CapsLock", "Caps", 21, 227, 206, 59);
        createSubButtonModel("keyboard_a", "A", 236, 227, 90, 59);
        createSubButtonModel("keyboard_s", "S", 336, 227, 90, 59);
        createSubButtonModel("keyboard_d", "D", 435, 227, 90, 59);
        createSubButtonModel("keyboard_f", "F", 534, 227, 90, 59);
        createSubButtonModel("keyboard_g", "G", 634, 227, 90, 59);
        createSubButtonModel("keyboard_h", "H", 733, 227, 90, 59);
        createSubButtonModel("keyboard_j", "J", 832, 227, 90, 59);
        createSubButtonModel("keyboard_k", "K", 932, 227, 90, 59);
        createSubButtonModel("keyboard_l", "L", 1031, 227, 90, 59);
        createSubButtonModel("keyboard_;", ";", 1130, 227, 90, 59);
        createSubButtonModel("keyboard_'", "'", 1230, 227, 90, 59);
        createSubButtonModel("keyboard_Enter", "Enter", 1329, 227, 173, 59);
        createSubButtonModel("keyboard_4_num", "4", 1511, 227, 90, 59);
        createSubButtonModel("keyboard_5_num", "5", 1610, 227, 90, 59);
        createSubButtonModel("keyboard_6_num", "6", 1710, 227, 90, 59);
        createSubButtonModel("keyboard_Enter_num", "Enter", 1809, 227, 90, 196);

        // 第五排
        createSubButtonModel("keyboard_Shift", "Shift", 21, 296, 258, 58);
        createSubButtonModel("keyboard_z", "Z", 288, 296, 90, 59);
        createSubButtonModel("keyboard_x", "X", 388, 296, 90, 59);
        createSubButtonModel("keyboard_c", "C", 487, 296, 90, 59);
        createSubButtonModel("keyboard_v", "V", 586, 296, 90, 59);
        createSubButtonModel("keyboard_b", "B", 686, 296, 90, 59);
        createSubButtonModel("keyboard_n", "N", 785, 296, 90, 59);
        createSubButtonModel("keyboard_m", "M", 884, 296, 90, 59);
        createSubButtonModel("keyboard_,", ",", 984, 296, 90, 59);
        createSubButtonModel("keyboard_.", ".", 1083, 296, 90, 59);
        createSubButtonModel("keyboard_Shift_R", "Shift", 1182, 296, 220, 59);
        createSubButtonModel("keyboard_↑", "↑", 1412, 296, 90, 59);
        createSubButtonModel("keyboard_7_num", "7", 1511, 296, 90, 59);
        createSubButtonModel("keyboard_8_num", "8", 1610, 296, 90, 59);
        createSubButtonModel("keyboard_9_num", "9", 1710, 296, 90, 59);

        // 第六排
        createSubButtonModel("keyboard_Ctrl", "Ctrl", 21, 364, 158, 59);
        createSubButtonModel("keyboard_Alt", "Alt", 189, 364, 158, 59);
        createSubButtonModel("keyboard_Win", "Win", 357, 364, 158, 59);
        createSubButtonModel("keyboard_Space", "Space", 525, 364, 549, 59);
        createSubButtonModel("keyboard_Alt_R", "Alt", 1083, 364, 105, 59);
        createSubButtonModel("keyboard_Ctrl_R", "Ctrl", 1198, 364, 105, 59);
        createSubButtonModel("keyboard_←", "←", 1312, 364, 90, 59);
        createSubButtonModel("keyboard_↓", "↓", 1412, 364, 90, 59);
        createSubButtonModel("keyboard_→", "→", 1511, 364, 90, 59);
        createSubButtonModel("keyboard_0_num", "0", 1610, 364, 90, 59);
        createSubButtonModel("keyboard_._num", ".", 1710, 364, 90, 59);

        this.mButtonList = new ArrayList<>();
        for (BaseButtonModel baseButtonModel : mModelList) {
            NormalButton normalButton = (NormalButton) EditFactory.createButton(context, baseButtonModel);
            if (normalButton != null) {
                normalButton.setOnClickListener(v -> {
                    if (v instanceof NormalButton) {
                        NormalButtonModel buttonModel = ((NormalButton) v).mButtonModel;
                        if (keyboardListener != null) {
                            NormalButtonModel normalButtonModel = EditFactory.defaultNormalButtonModel(buttonModel.key, buttonModel.normalViewModel.textContent);
                            keyboardListener.onButtonClicked(normalButtonModel);
                        }
                    }
                });

                normalButton.setBackgroundResource(R.drawable.shape_keyboard_select);

                addView(normalButton);
                this.mButtonList.add(normalButton);
            }
        }
    }

    public void onLayout(boolean changed, int l, int t, int r, int b) {
        for (NormalButton layoutView : this.mButtonList) {
            layoutView.layoutView(0, 0, getWidth(), getHeight());
        }
    }

    private void createSubButtonModel(String str, String textContent, int left, int top, int width, int height) {
        NormalButtonModel normalButtonModel = new NormalButtonModel();
        normalButtonModel.key = str;
        normalButtonModel.clickMode = IBaseButton.ClickMode.NORMAL.getName();
        normalButtonModel.top = String.valueOf(top);
        normalButtonModel.left = String.valueOf(left);
        normalButtonModel.width = String.valueOf(width);
        normalButtonModel.height = String.valueOf(height);
        normalButtonModel.normalViewModel.textSize = "24";
        normalButtonModel.normalViewModel.textColor = "#FFEEEEEC";
//        normalButtonModel.normalViewModel.bgColor = "#CC000000";
        normalButtonModel.normalViewModel.textContent = textContent;
//        normalButtonModel.pressedViewModel.bgColor = "#88000000";
        normalButtonModel.pressedViewModel.textColor = "#FF2684FF";
        normalButtonModel.normalViewModel.iconFileName = "";
        normalButtonModel.pressedViewModel.iconFileName = "";
        this.mModelList.add(normalButtonModel);
    }

}
