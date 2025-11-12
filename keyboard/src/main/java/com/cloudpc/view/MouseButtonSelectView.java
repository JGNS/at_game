package com.cloudpc.view;

import android.content.Context;
import android.graphics.Color;
import android.widget.RelativeLayout;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;

import java.util.ArrayList;
import java.util.List;

// C0065m
public class MouseButtonSelectView extends ButtonSelectView {

    private static String TAG = MouseButtonSelectView.class.getSimpleName();

    protected List<EditorButton> mButtonList;
    protected List<BaseButtonModel> mModelList;

    public MouseButtonSelectView(Context context) {
        super(context);
        setBackgroundColor(Color.parseColor("#CC000000"));
    }

    public RelativeLayout.LayoutParams layoutParams() {
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, EditUtil.absoluteValue(422));
        layoutParams.addRule(9, 1);
        layoutParams.addRule(12, 1);
        return layoutParams;
    }

    protected void initAllSubButtonView(Context context) {
        this.mModelList = new ArrayList<>();
        createSubButtonModel("mouse_left", 100, 131, 160, 160);
        createSubButtonModel("mouse_right", 320, 131, 160, 160);
        createSubButtonModel("mouse_middle", 540, 131, 160, 160);
        createSubButtonModel("mouse_scroll_up", 760, 131, 160, 160);
        createSubButtonModel("mouse_scroll_down", 980, 131, 160, 160);
        createSubButtonModel("dpad_↑→↓←", 1241, 81, 260, 260);
        createSubButtonModel("dpad_wdsa", 1561, 81, 260, 260);

        this.mButtonList = new ArrayList<>();
        for (BaseButtonModel editorButton : this.mModelList) {
            EditorButton editorButton2 = new EditorButton(context, editorButton);

            editorButton2.canMove = false;
            editorButton2.setOnClickListener(view -> {
                if (view instanceof EditorButton) {
                    EditorButton editorButton1 = (EditorButton) view;
                    if (keyboardListener != null) {
                        keyboardListener.onButtonClicked(EditFactory.createDefaultButtonModel(editorButton1.model.key));
                    }
                }
            });
            addView(editorButton2);
            this.mButtonList.add(editorButton2);
        }
    }

    private void createSubButtonModel(String str, int left, int top, int width, int height) {
        BaseButtonModel createDefaultButtonModel = EditFactory.createDefaultButtonModel(str);
        if (createDefaultButtonModel != null) {
            createDefaultButtonModel.top = String.valueOf(top);
            createDefaultButtonModel.left = String.valueOf(left);
            createDefaultButtonModel.width = String.valueOf(width);
            createDefaultButtonModel.height = String.valueOf(height);
            this.mModelList.add(createDefaultButtonModel);
        }
    }

    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        for (EditorButton layoutView : this.mButtonList) {
            layoutView.layoutView(getWidth(), getHeight());
        }
    }
}
