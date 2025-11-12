package com.antong.keyboard;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.Service;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.antong.keyboard.textkeyboard.DLKeyboardViewListener;

public class ATVirInputKBDialog extends Dialog {

    public ATVirInputKBDialog(@NonNull Context context) {
        super(context, R.style.antong_virtual_dialog);
        Activity activity = getActivityFromContext(context);
        if (activity != null) {
            int flag = activity.getWindow().getDecorView().getSystemUiVisibility();
            if (Build.VERSION.SDK_INT >= 28) {
                int mode = activity.getWindow().getAttributes().layoutInDisplayCutoutMode;
                WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.layoutInDisplayCutoutMode = mode;
                getWindow().setAttributes(lp);
            }
            getWindow().getDecorView().setSystemUiVisibility(flag);
        }

        DLKeyboardView dlKeyboardView = new DLKeyboardView(context);
        setContentView(dlKeyboardView);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) dlKeyboardView.getLayoutParams();
        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
        params.height = ViewGroup.LayoutParams.MATCH_PARENT;
        dlKeyboardView.setLayoutParams(params);

        dlKeyboardView.setDLKeyboardListener(new DLKeyboardViewListener() {
            @Override
            public void onKeyDown(int keyCode) {
                if (keyCode == DLKeyboardView.HIDE_KEYBOARD_CODE) {
                    dismiss();
                } else {
                    if (dLKeyboardListener != null) {
                        dLKeyboardListener.onKeyDown(keyCode);
                    }
                }
            }

            @Override
            public void onKeyUp(int keyCode) {
                if (dLKeyboardListener != null) {
                    dLKeyboardListener.onKeyUp(keyCode);
                }
            }
        });
    }

    private DLKeyboardViewListener dLKeyboardListener;

    public void setDLKeyboardListener(DLKeyboardViewListener dlKeyboardListener) {
        this.dLKeyboardListener = dlKeyboardListener;
    }

    public Activity getActivityFromContext(Context context) {
        if (context == null) {
            return null;
        }
        if (context instanceof Activity) {
            return (Activity) context;
        }
        if ((context instanceof Application) || (context instanceof Service)) {
            return null;
        }
        Context c = context;
        while (c != null && (c instanceof ContextWrapper)) {
            c = ((ContextWrapper) c).getBaseContext();
            if (c instanceof Activity) {
                return (Activity) c;
            }
        }
        return null;
    }
}
