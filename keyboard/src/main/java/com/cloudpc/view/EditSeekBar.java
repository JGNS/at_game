package com.cloudpc.view;


import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.cloudpc.keyboard.utils.EditUtil;

// C0059i
public class EditSeekBar extends View {
    private static final String TAG = "EditSeekBar";

    private static final String mTips = "调整大小";
    private Bitmap mCircleBitmap;
    private Rect mCircleRect;
    private int mCircleTouchInset;
    private int mCircleWidth;
    public Paint mProgressBgPaint;
    private RectF mProgressBoundRect;
    private float mProgressHeight;
    private float mProgressLeft;
    private IProgressListener mProgressListener;
    public Paint mProgressPaint;
    private RectF mProgressRect;
    public float mProgressValue;
    private float mProgressWidth;
    private int mTextCenterX;
    private int mTextCenterY;
    private Paint mTextPaint;

    public interface IProgressListener {
        void onProgressChange(float f);
    }

    public EditSeekBar(Context context) {
        this(context, null);
    }

    public EditSeekBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public EditSeekBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, EditUtil.absoluteValue(210));
        layoutParams.addRule(9, 1);
        layoutParams.addRule(12, 1);
        setClickable(true);
        setLayoutParams(layoutParams);
        setBackgroundColor(Color.argb(76, 0, 0, 0));
        commonInit();
    }

    public void setProgressListener(IProgressListener iProgressListener) {
        this.mProgressListener = iProgressListener;
    }

    public void setProgress(float f) {
        this.mProgressValue = f;
        invalidate();
    }

    private void commonInit() {
        this.mProgressHeight = (float) EditUtil.absoluteValue(16);
        this.mProgressValue = 0.5f;
        this.mProgressPaint = new Paint();
        this.mProgressPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mProgressPaint.setStrokeWidth((float) EditUtil.absoluteValue(16));
        this.mProgressBgPaint = new Paint();
        this.mProgressBgPaint.setARGB(204, 255, 255, 255);
        float absoluteValue = (float) EditUtil.absoluteValue(2);
        this.mProgressBgPaint.setStrokeWidth(absoluteValue);
        this.mProgressBgPaint.setStyle(Paint.Style.STROKE);
        this.mProgressLeft = (float) EditUtil.absoluteValue(272);
        this.mProgressWidth = (float) EditUtil.absoluteValue(1471);
        this.mProgressRect = new RectF(this.mProgressLeft, (float) EditUtil.absoluteValue(100), (float) EditUtil.absoluteValue(1743), (float) EditUtil.absoluteValue(116));
        float f = absoluteValue / 2.0f;
        this.mProgressBoundRect = new RectF(this.mProgressRect.left + f, this.mProgressRect.top + f, this.mProgressRect.right - f, this.mProgressRect.bottom - f);
        this.mProgressRect = new RectF(this.mProgressRect.left + (this.mProgressHeight / 2.0f), this.mProgressRect.top + (this.mProgressHeight / 2.0f), this.mProgressRect.right - (this.mProgressHeight / 2.0f), this.mProgressRect.bottom - (this.mProgressHeight / 2.0f));
        this.mCircleBitmap = EditUtil.getBitmap(this, "tcg_edit_process_btn");
        this.mCircleWidth = EditUtil.absoluteValue(40);
        this.mCircleRect = new Rect(0, EditUtil.absoluteValue(80), this.mCircleWidth, EditUtil.absoluteValue(132));
        this.mCircleTouchInset = 20;
        this.mTextPaint = new Paint();
        this.mTextPaint.setStyle(Paint.Style.FILL);
        this.mTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        this.mTextPaint.setTextSize((float) EditUtil.absoluteValue(36));
        this.mTextPaint.setTextAlign(Paint.Align.CENTER);
        this.mTextPaint.setColor(Color.parseColor("#FFE2E2E2"));

        Rect rect = new Rect();
        this.mTextPaint.getTextBounds(mTips, 0, 4, rect);
        this.mTextCenterX = EditUtil.absoluteValue(137);
        this.mTextCenterY = EditUtil.absoluteValue(101) + (rect.height() / 2);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked != 0) {
            if (actionMasked != 2) {
                return true;
            }
            float x = (motionEvent.getX() - this.mProgressLeft) / this.mProgressWidth;
            if (((double) x) < 1.0E-5d) {
                x = 0.0f;
            }
            if (((double) x) > 1.00001d) {
                x = 1.0f;
            }
            if (Math.abs(x - this.mProgressValue) <= 0.01f) {
                return true;
            }
            setProgress(x);
            IProgressListener iProgressListener = this.mProgressListener;
            if (iProgressListener == null) {
                return true;
            }
            iProgressListener.onProgressChange(x);
            return true;
        } else if (motionEvent.getX() < ((float) (this.mCircleRect.left - this.mCircleTouchInset)) || motionEvent.getX() > ((float) (this.mCircleRect.right + this.mCircleTouchInset)) || motionEvent.getY() < ((float) (this.mCircleRect.top - this.mCircleTouchInset)) || motionEvent.getY() > ((float) (this.mCircleRect.bottom + this.mCircleTouchInset))) {
            return false;
        } else {
            return true;
        }
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawMyText(canvas);
        drawProgress(canvas);
    }

    private void drawMyText(Canvas canvas) {
        canvas.drawText(mTips, 0, 4, (float) this.mTextCenterX, (float) this.mTextCenterY, this.mTextPaint);
    }

    private void drawProgress(Canvas canvas) {
        this.mProgressPaint.setARGB(204, 0, 0, 0);
        canvas.drawLine(this.mProgressRect.left, this.mProgressRect.top, this.mProgressRect.right, this.mProgressRect.top, this.mProgressPaint);
        RectF rectF = this.mProgressBoundRect;
        float f = this.mProgressHeight;
        canvas.drawRoundRect(rectF, f / 2.0f, f / 2.0f, this.mProgressBgPaint);
        int i = ((int) (this.mProgressValue * (this.mProgressRect.right - this.mProgressRect.left))) + ((int) this.mProgressRect.left);
        this.mProgressPaint.setARGB(204, 255, 255, 255);
        this.mProgressPaint.setColor(-1);
        canvas.drawLine(this.mProgressRect.left, this.mProgressRect.top, (float) i, this.mProgressRect.top, this.mProgressPaint);
        Bitmap bitmap = this.mCircleBitmap;
        if (bitmap != null) {
            double d = i;
            int i2 = this.mCircleWidth;
            int i3 = (int) (d - (((double) i2) / 2.0d));
            Rect rect = this.mCircleRect;
            rect.left = i3;
            rect.right = i3 + i2;
            canvas.drawBitmap(bitmap, null, rect, null);
        }
    }
}