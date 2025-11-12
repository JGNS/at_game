package com.cloudpc.view;


import android.content.Context;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.gamexigua.watermelon.keyboard.R;
import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;

import java.util.ArrayList;

// C0077w
public class XBoxButtonSelectView extends MouseButtonSelectView {

    private ImageView mPS4BgView;
    private ImageView mXboxBgView;

    public XBoxButtonSelectView(Context context) {
        super(context);
    }

    @Override
    public RelativeLayout.LayoutParams layoutParams() {
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(LayoutParams.MATCH_PARENT, EditUtil.absoluteValue(500));
        layoutParams.addRule(9, 1);
        layoutParams.addRule(12, 1);
        return layoutParams;
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);

        int width = EditUtil.absoluteValue(260);
        int top = EditUtil.absoluteValue(199);
        int left = EditUtil.absoluteValue(110);
        int bottom = top + width;
        this.mPS4BgView.layout(left, top, left + width, bottom);

        int absoluteValue4 = EditUtil.absoluteValue(470);
        this.mXboxBgView.layout(absoluteValue4, top, width + absoluteValue4, bottom);
    }


    protected void initAllSubButtonView(Context context) {
        this.mXboxBgView = new ImageView(context);
        this.mXboxBgView.setImageResource(R.drawable.tcg_select_xbox_bgview);
        this.mXboxBgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(this.mXboxBgView);
        this.mPS4BgView = new ImageView(context);
        this.mPS4BgView.setImageResource(R.drawable.tcg_select_xbox_bgview);
        this.mPS4BgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(this.mPS4BgView);
        this.mModelList = new ArrayList<>();
        createSubButtonModel("gamepad_l3", "L3", 110, 40, 100, 100);
        createSubButtonModel("trigger_lt_max", "LT", 270, 40, 100, 100);
        createSubButtonModel("gamepad_lb", "LB", 430, 40, 100, 100);
        createSubButtonModel("gamepad_rb", "RB", 1390, 40, 100, 100);
        createSubButtonModel("trigger_rt_max", "RT", 1550, 40, 100, 100);
        createSubButtonModel("gamepad_r3", "R3", 1710, 40, 100, 100);
        createSubButtonModel("gamepad_select", "Select", 785, 57, 150, 68);
        createSubButtonModel("gamepad_start", "Start", 985, 57, 150, 68);
        createSubButtonModel("gamepad_x", "X", 470, 279, 100, 100);
        createSubButtonModel("gamepad_y", "Y", 550, 199, 100, 100);
        createSubButtonModel("gamepad_a", "A", 550, 359, 100, 100);
        createSubButtonModel("gamepad_b", "B", 630, 279, 100, 100);
        createSubButtonModel("gamepad_ps4_x", "", 110, 279, 100, 100);
        createSubButtonModel("gamepad_ps4_y", "", 190, 199, 100, 100);
        createSubButtonModel("gamepad_ps4_a", "", 190, 359, 100, 100);
        createSubButtonModel("gamepad_ps4_b", "", 270, 279, 100, 100);
        createSubButtonModel("dpad_xbox", 830, 198, 260, 260);
        createSubButtonModel("stick_left", 1190, 198, 260, 260);
        createSubButtonModel("stick_right", 1550, 198, 260, 260);
        this.mButtonList = new ArrayList<>();
        for (BaseButtonModel editorButton : this.mModelList) {
            EditorButton editorButton2 = new EditorButton(context, editorButton);
            editorButton2.canMove = false;
            editorButton2.setOnClickListener(view -> {
                if (view instanceof EditorButton) {
                    EditorButton editorButton1 = (EditorButton) view;
                    if (this.keyboardListener == null) {
                        return;
                    }
                    if (editorButton1.model instanceof NormalButtonModel) {
                        this.keyboardListener.onButtonClicked(EditFactory.defaultNormalButtonModel(editorButton1.model.key,
                                ((NormalButtonModel) editorButton1.model).normalViewModel.textContent));
                    } else {
                        this.keyboardListener.onButtonClicked(EditFactory.createDefaultButtonModel(editorButton1.model.key));
                    }
                }
            });
            addView(editorButton2);
            this.mButtonList.add(editorButton2);
        }
    }


    private void createSubButtonModel(String str, String str2, int left, int top, int width, int height) {
        ((NormalButtonModel) createSubButtonModel(str, left, top, width, height)).normalViewModel.textContent = str2;
    }

    private BaseButtonModel createSubButtonModel(String str, int left, int top, int width, int height) {
        BaseButtonModel createDefaultButtonModel = EditFactory.createDefaultButtonModel(str);
        if (createDefaultButtonModel != null) {
            createDefaultButtonModel.top = String.valueOf(top);
            createDefaultButtonModel.left = String.valueOf(left);
            createDefaultButtonModel.width = String.valueOf(width);
            createDefaultButtonModel.height = String.valueOf(height);
            this.mModelList.add(createDefaultButtonModel);
        }
        return createDefaultButtonModel;
    }
}
