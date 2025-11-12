package com.cloudpc.view;

import android.content.Context;
import android.widget.RelativeLayout;

import com.cloudpc.keyboard.model.BaseButtonModel;

// C0056g
public class ButtonSelectView extends RelativeLayout {

    public KeyboardListener keyboardListener;

    public ButtonSelectView(Context context) {
        super(context);
        setLayoutParams(layoutParams());
        initAllSubButtonView(context);
    }

    public interface KeyboardListener {
        void onButtonClicked(BaseButtonModel baseButtonModel);
    }

    public void setKeyboardListener(KeyboardListener keyboardListener) {
        this.keyboardListener = keyboardListener;
    }

    protected RelativeLayout.LayoutParams layoutParams() {
        throw new RuntimeException("Stub!");
    }

    protected void initAllSubButtonView(Context context) {
        throw new RuntimeException("Stub!");
    }

    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        throw new RuntimeException("Stub!");
    }
}
