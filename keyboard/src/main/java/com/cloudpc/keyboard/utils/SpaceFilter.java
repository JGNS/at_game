package com.cloudpc.keyboard.utils;

import android.text.InputFilter;
import android.text.Spanned;

public class SpaceFilter implements InputFilter {
    @Override
    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
        if (source.toString().trim().length() == 0) {
            return "";
        } else {
            return null;
        }
    }
}
