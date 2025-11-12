package com.cloudpc.keyboard.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;

import com.cloudpc.keyboard.utils.EditUtil;

// C0064l
public class MenuButtonView extends AppCompatTextView {

    public Paint paint;
    public float strokeWidth;
    public boolean isSelected;

    public MenuButtonView(Context context, String str, int leftMargin, int topMargin, int width, int height) {
        this(context, str);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(width), EditUtil.absoluteValue(height));
        layoutParams.addRule(10, 1);
        layoutParams.addRule(9, 1);
        layoutParams.topMargin = EditUtil.absoluteValue(topMargin);
        layoutParams.leftMargin = EditUtil.absoluteValue(leftMargin);
        setLayoutParams(layoutParams);
    }

    public MenuButtonView(@NonNull Context context, String str) {
        super(context);
        this.isSelected = false;
        setBackgroundColor(Color.parseColor("#4D000000"));
        setText(str);
        setTextColor(Color.parseColor("#F4F4F4"));
        setTextSize(0, EditUtil.absoluteValue(30));
        setGravity(17);
        setIncludeFontPadding(false);
        this.strokeWidth = (float) EditUtil.absoluteValue(2);

        this.paint = new Paint();
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(this.strokeWidth);
        this.paint.setColor(Color.parseColor("#80FFFFFF"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.strokeWidth > 0.001f) {
            RectF rectF = new RectF();
            float f = this.strokeWidth * 0.5f;
            rectF.top = f;
            rectF.left = f;
            rectF.right = ((float) getWidth()) - (this.strokeWidth * 0.5f);
            float f2 = this.strokeWidth;
            rectF.bottom = ((float) getHeight()) - (0.5f * f2);
            canvas.drawRoundRect(rectF, f2, f2, this.paint);
        }
    }


    public void setStrokeWidth(float f) {
        this.strokeWidth = f;
    }

    public boolean isSelected() {
        return this.isSelected;
    }

    public void setSelected(boolean isSelected) {
        int backgroundColor;
        this.isSelected = isSelected;
        if (isSelected) {
            backgroundColor = Color.parseColor("#33FFFFFF");
        } else {
            backgroundColor = Color.parseColor("#4D000000");
        }
        setBackgroundColor(backgroundColor);
    }
}
