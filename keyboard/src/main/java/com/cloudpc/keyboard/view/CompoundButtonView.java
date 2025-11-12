package com.cloudpc.keyboard.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.View;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.CompoundButtonModel;
import com.cloudpc.keyboard.utils.EditUtil;

public class CompoundButtonView extends View implements IBaseButtonView {
    private static final String TAG = "CompoundButtonView";

    public int mCenterX;
    public int mCenterY;
    public int mOuterRadius;
    public int mInnerRadius;
    protected Rect mOuterRect;
    protected Rect mInnerRect;
    protected Bitmap mOuterBitmap;
    protected Bitmap mInnerBitmap;
    protected Bitmap mInnerNormalBitmap;
    protected Bitmap mInnerPressedBitmap;

    public CompoundButtonView(Context context) {
        super(context);
    }

    @Override
    public void layoutView(int left, int top, int suggestedWidth, int suggestedHeight) {
        this.mCenterX = left + this.mOuterRadius;
        this.mCenterY = top + this.mOuterRadius;
        super.layout(left, top, left + 2 * this.mOuterRadius, top + 2 * this.mOuterRadius);
    }

    public void updateWithModel(BaseButtonModel model) {
        if (model instanceof CompoundButtonModel) {
            CompoundButtonModel compoundModel = (CompoundButtonModel) model;

            this.mOuterRadius = EditUtil.absoluteValue(model.width) / 2;
            this.mInnerRadius = EditUtil.absoluteValue(compoundModel.innerRadius);

            int innerLeft = this.mOuterRadius - this.mInnerRadius;
            int innerTop = this.mOuterRadius - this.mInnerRadius;

            this.mInnerRect = new Rect(innerLeft, innerTop, innerLeft + 2 * this.mInnerRadius, innerTop + 2 * this.mInnerRadius);
            this.mOuterRect = new Rect(0, 0, 2 * this.mOuterRadius, 2 * this.mOuterRadius);

            if (compoundModel.outerIconName != null && compoundModel.outerIconName.length() > 0) {
                this.mOuterBitmap = EditUtil.getBitmap(this, compoundModel.outerIconName);
            }

            if (compoundModel.innerNormalIconName != null && compoundModel.innerNormalIconName.length() > 0) {
                this.mInnerNormalBitmap = EditUtil.getBitmap(this, compoundModel.innerNormalIconName);
                this.mInnerBitmap = this.mInnerNormalBitmap;
            }

            if (compoundModel.innerPressedIconName != null && compoundModel.innerPressedIconName.length() > 0) {
                this.mInnerPressedBitmap = EditUtil.getBitmap(this, compoundModel.innerPressedIconName);
            }
        }
    }

    public void setInnerCenter(int centerX, int centerY) {
        int innerCenterX = centerX - this.getLeft();
        int innerCenterY = centerY - this.getTop();
        this.mInnerRect = new Rect(innerCenterX - this.mInnerRadius, innerCenterY - this.mInnerRadius,
                innerCenterX + this.mInnerRadius, innerCenterY + this.mInnerRadius);
        this.invalidate();
    }

    public void setPressedStatus(boolean isPressed) {
        this.mInnerBitmap = isPressed ? this.mInnerPressedBitmap : this.mInnerNormalBitmap;
        if (!isPressed) {
            int innerLeft = this.mOuterRadius - this.mInnerRadius;
            int innerTop = this.mOuterRadius - this.mInnerRadius;
            this.mInnerRect = new Rect(innerLeft, innerTop, innerLeft + 2 * this.mInnerRadius, innerTop + 2 * this.mInnerRadius);
        }

        this.invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mOuterBitmap != null) {
            canvas.drawBitmap(this.mOuterBitmap, null, this.mOuterRect, null);
        }

        if (this.mInnerBitmap != null && this.mInnerRadius > 0) {
            canvas.drawBitmap(this.mInnerBitmap, null, this.mInnerRect, null);
        }
    }
}
