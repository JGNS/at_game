package com.cloudpc.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;

import com.gamexigua.watermelon.keyboard.R;

// C0076v
public class SublineView extends View {

    private final Paint mPaint = new Paint();
    private final Path mPath;

    public SublineView(Context context) {
        super(context);
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        this.mPaint.setStrokeWidth(1.0f);
        this.mPaint.setColor(ContextCompat.getColor(context, R.color.black));
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setPathEffect(new DashPathEffect(new float[]{3.0f, 5.0f, 30.0f, 20.0f}, 0.0f));
        this.mPath = new Path();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (!changed) {
            return;
        }

        this.mPath.reset();
        int width = getWidth();
        int height = getHeight();

        int ceil = (int) Math.ceil(((double) height) / 10.0d);

        int tempY = ceil;

        while (true) {
            int y = tempY;
            if (y >= height - 1) {
                break;
            }

            this.mPath.moveTo(0.0f, y);
            this.mPath.lineTo(width, y);

            tempY = y + ceil;
        }

        int tempX = ceil;
        while (true) {
            int x = tempX;
            if (x >= width - 1) {
                return;
            }
            this.mPath.moveTo(x, 0.0f);
            this.mPath.lineTo(x, height);
            tempX = x + ceil;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(this.mPath, this.mPaint);
    }
}
