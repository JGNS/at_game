package com.cloudpc.keyboard.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.ViewGroup;

import com.cloudpc.keyboard.model.StickButtonModel;

@SuppressLint("ViewConstructor")
public class StickButtonView extends CompoundButtonView {

    public StickButtonView(Context context, StickButtonModel model) {
        super(context);
        setClickable(false);
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        updateWithModel(model);
    }
}
