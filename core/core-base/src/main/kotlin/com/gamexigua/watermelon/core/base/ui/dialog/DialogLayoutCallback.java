package com.gamexigua.watermelon.core.base.ui.dialog;

import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public interface DialogLayoutCallback {
    int bindTheme();

    int bindLayout();

    void initView(@NonNull BaseDialogFragment dialog, @NonNull View contentView);

    void setWindowStyle(@Nullable Window window);

    void onCancel(@NonNull BaseDialogFragment dialog);

    void onDismiss(@NonNull BaseDialogFragment dialog);
}