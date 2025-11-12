package com.cloudpc.keyboard.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.View;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EditUtil {
    public static final float M_PI = 3.1415927f;
    public static final float M_PI_2 = 1.5707964f;
    public static final float M_PI_2_X_3 = 4.712389f;
    public static final float M_PI_6 = 0.5235988f;
    public static final float M_P_IX_2 = 6.2831855f;
    private static final String TAG = "EditUtil";

    public static float editorParentViewWidth;
    private static Map<String, Bitmap> iconBitmapCache;

    public static int screenWidth;
    public static int screenHeight;

    public static void setScreenInfo(int screenWidth, int screenHeight) {
        EditUtil.screenWidth = screenWidth;
        EditUtil.screenHeight = screenHeight;
        EditUtil.pixelPerUIPoint = screenWidth / 1920.0f;
    }

    public static float pixelPerUIPoint;

    public static int absoluteValue(int i) {
        return (int) (pixelPerUIPoint * ((float) i));
    }

    public static int absoluteValue(String str) {
        return (int) absoluteFloatValue(str, editorParentViewWidth);
    }

    public static String pixelPercentString(float f) {
        return String.format(Locale.CHINA, "%.4f%%", f);
    }

    public static float absoluteFloatValue(String str, float value) {
        if (str != null && str.length() >= 1) {
            boolean isPercent = false;
            if (str.endsWith("%")) {
                isPercent = true;
                str = str.substring(0, str.length() - 1);
            }

            float parseFloat = Float.parseFloat(str);
            if (isPercent) {
                parseFloat *= value;
            } else {
                parseFloat = (float) absoluteValue((int) parseFloat);
            }

            if ((double) parseFloat < -1.0E-5) {
                parseFloat += value;
            }

            return parseFloat;
        } else {
            return 0f;
        }
    }

    public static int getResourceId(View view, String str) {
        return view.getResources().getIdentifier(str, "drawable", view.getContext().getApplicationInfo().packageName);
    }

    public static Bitmap getBitmap(View view, String str) {
        if (iconBitmapCache == null) {
            iconBitmapCache = new HashMap<>();
        }

        if (str == null || str.length() < 1) {
            return null;
        }

        if (iconBitmapCache.containsKey(str)) {
            return iconBitmapCache.get(str);
        }


        int identifier = view.getResources().getIdentifier(str, "drawable", view.getContext().getApplicationInfo().packageName);
        if (identifier == 0) {
            return null;
        }

        Bitmap bitmap = null;

        try {
            bitmap = BitmapFactory.decodeResource(view.getResources(), identifier);
            if (bitmap != null && bitmap.getWidth() > 1) {
                iconBitmapCache.put(str, bitmap);
            }
        } catch (NullPointerException exception) {
            exception.printStackTrace();
        }

        return bitmap;
    }

    public static void clearAllCache() {
        if (iconBitmapCache != null) {
            iconBitmapCache.clear();
            iconBitmapCache = null;
        }
    }
}
