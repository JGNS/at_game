package com.cloudpc.keyboard.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.NormalButtonViewModel;
import com.cloudpc.keyboard.utils.EditUtil;

import java.util.Locale;

// C0022d
public class NormalButtonView extends View implements IBaseButtonView {

    private static String TAG = "NormalButtonView";

    public final TextPaint mTextPaint;
    private NormalButtonViewModel model;
    public Bitmap mIconBitmap;
    public String textContent;
    public String description;
    public Rect mTextBounds;
    public int textSize;

    public NormalButtonView(Context context, NormalButtonViewModel model) {
        this(context, model, "");
    }

    public NormalButtonView(Context context, NormalButtonViewModel model, String description) {
        super(context);
        this.description = description;

        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setClickable(false);

        mTextPaint = new TextPaint();
        mTextPaint.setStyle(Paint.Style.FILL);
        mTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        mTextPaint.setTextAlign(Paint.Align.LEFT);

        this.mTextBounds = new Rect();
        updateWithModel(model);
    }

    @Override
    public void layoutView(int left, int top, int suggestedWidth, int suggestedHeight) {
        layout(left, top, suggestedWidth, suggestedHeight);
        autoFitTextSize();
    }

    public void updateWithModel(BaseButtonModel model) {
        if (model instanceof NormalButtonViewModel) {
            this.model = (NormalButtonViewModel) model;
            if (!TextUtils.isEmpty(this.model.bgColor)) {
                this.setBackgroundColor(Color.parseColor(this.model.bgColor));
            }

            if (!TextUtils.isEmpty(this.model.iconFileName)) {
                this.mIconBitmap = EditUtil.getBitmap(this, this.model.iconFileName);
            }

            if (!TextUtils.isEmpty(this.model.textColor)) {
                this.mTextPaint.setColor(Color.parseColor(this.model.textColor));
            }
            StringBuilder stringBuilder = new StringBuilder();

            if (!TextUtils.isEmpty(description)) {
                stringBuilder.append(description)
                        .append("\r\n")
                        .append(this.model.textContent);
                this.textContent = stringBuilder.toString();
            } else if (!TextUtils.isEmpty(this.model.textContent)) {
                stringBuilder.append(this.model.textContent);
            } else {
                if (!TextUtils.isEmpty(this.textContent)) {
                    stringBuilder.append(this.textContent);
                }
            }

            this.textContent = stringBuilder.toString();

            this.textSize = 0;
        } else {
            Log.e(TAG, String.format(Locale.ENGLISH, "mode:%s is not handled.", model));
        }
    }

    /**
     * 自动根据view的宽度，缩小Text的字体大小
     */
    private void autoFitTextSize() {
        if (this.textSize != 0 || textContent == null || textContent.length() == 0) {
            return;
        }

        this.textSize = EditUtil.absoluteValue(30);
        String modelTextSize = model.textSize;

        if (modelTextSize != null && modelTextSize.length() > 0) {
            this.textSize = EditUtil.absoluteValue(modelTextSize);
        }

        Rect rect = new Rect();
        int length = this.textContent.length();
        int width = getWidth() - 8;
        if (width <= -1) {
            return;
        }

        while (true) {
            mTextPaint.setTextSize(this.textSize);
            mTextPaint.getTextBounds(this.textContent, 0, length, rect);
            if (rect.width() <= width) {
                this.mTextBounds = rect;
                return;
            }

            this.textSize--;
        }
    }

    private Rect bitmapRect;

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mIconBitmap != null && getWidth() > 0) {
            if (bitmapRect == null) {
                bitmapRect = new Rect();
            }

            bitmapRect.left = 0;
            bitmapRect.top = 0;
            bitmapRect.right = getWidth();
            bitmapRect.bottom = getHeight();
            canvas.drawBitmap(this.mIconBitmap, null, bitmapRect, null);
        }

        if (TextUtils.isEmpty(textContent)) {
            return;
        }

        drawCenterMultiText(canvas);
    }

    private void drawCenterMultiText(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();

        if (!TextUtils.isEmpty(textContent)) {
            canvas.translate(width / 2.0f, height / 2.0f);

            // 设置宽度超过当前宽度时换行，其实也用不着，因为会自动缩小文字大小
            StaticLayout staticLayout = new StaticLayout(textContent, mTextPaint,
                    width, Layout.Alignment.ALIGN_CENTER, 1, 0, false);

            int staticLayoutWidth = staticLayout.getWidth();
            int staticLayoutHeight = staticLayout.getHeight();

            canvas.save();
            // StaticLayout默认从（0，0）点开始绘制
            // 如果需要调整位置，只能在绘制之前移动Canvas的起始坐标
            canvas.translate(-staticLayoutWidth / 2.0f, -staticLayoutHeight / 2.0f);
            staticLayout.draw(canvas);
            canvas.restore();
        }
    }
}
