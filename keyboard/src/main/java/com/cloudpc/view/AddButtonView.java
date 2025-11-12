package com.cloudpc.view;

import android.content.Context;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.RelativeLayout;

import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.view.BaseEditView;
import com.cloudpc.keyboard.view.MenuButtonView;

import java.util.Collections;

// C0041a
public class AddButtonView extends BaseEditView {

    public final int mButtonType;

    public AddButtonView(Context context, int buttonType) {
        super(context);
        this.mButtonType = buttonType;
    }

    @Override
    protected void onReturnClicked() {
        if (this.mEditListener != null) {
            this.mEditListener.onFinishEdit(false, null);
        }
    }

    @Override
    protected void createSubviews() {
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(160), EditUtil.absoluteValue(72));
        layoutParams.addRule(10, 1);
        layoutParams.addRule(11, 1);
        layoutParams.topMargin = EditUtil.absoluteValue(24);
        layoutParams.rightMargin = EditUtil.absoluteValue(30);

        MenuButtonView menuButtonView = new MenuButtonView(getContext(), "完成");

        this.mTitleView.addView(menuButtonView, layoutParams);
        menuButtonView.setOnClickListener(new AddButtonViewOnClickListener(this));

        setTitleContent("点击添加按钮");

        Context context = getContext();
        int i = this.mButtonType;

        ButtonSelectView keyboardSelectView;

        if (i == 0) {
            keyboardSelectView = new KeyboardSelectView(context);
        } else if (i == 1) {
            keyboardSelectView = new MouseButtonSelectView(context);
        } else if (i == 2) {
            keyboardSelectView = new XBoxButtonSelectView(context);
        } else {
            keyboardSelectView = null;
        }
        if (keyboardSelectView == null) {
             Log.e("AddNewButtonView", "cannot create select view for:" + this.mButtonType);
            return;
        }
        keyboardSelectView.setKeyboardListener(baseButtonModel -> {
            if (mEditListener != null) {
                mEditListener.onFinishEdit(true, Collections.singletonList(baseButtonModel));
            }
        });
        addView(keyboardSelectView);
    }

    @Override
    protected void layoutSubviews() {
        //    LogUtils.d("AddNewButtonView", "layoutSubviews");
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        super.dispatchTouchEvent(ev);
        return true;
    }
}
