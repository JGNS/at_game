package com.cloudpc.view;

import android.view.View;

public class AddButtonViewOnClickListener implements View.OnClickListener {

    public final AddButtonView mAddButtonView;

    public AddButtonViewOnClickListener(AddButtonView addButtonView) {
        this.mAddButtonView = addButtonView;
    }

    @Override
    public void onClick(View v) {
        if (this.mAddButtonView.mEditListener != null) {
            this.mAddButtonView.mEditListener.onFinishEdit(false, null);
        }
    }
}
