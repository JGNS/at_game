package com.cloudpc.keyboard.view;


import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.ViewGroup;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.utils.EditUtil;

import java.util.List;

// C0020b
public class DpadButtonView extends CompoundButtonView {

    public final Paint paint;
    public DpadButtonModel mModel;

    public DpadButtonView(Context context, DpadButtonModel model) {
        super(context);
        setClickable(false);
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(EditUtil.absoluteValue(30));
        paint.setTextAlign(Paint.Align.LEFT);
        updateWithModel(model);
    }

    public void updateWithModel(BaseButtonModel model) {
        super.updateWithModel(model);
        if (model instanceof DpadButtonModel) {
            DpadButtonModel dpadButtonModel = (DpadButtonModel) model;
            this.mModel = dpadButtonModel;
            List<NormalButtonModel> buttonList = dpadButtonModel.buttonList;

            if (buttonList == null || buttonList.size() != 4) {
                return;
            }

            if (this.mModel.textColor != null && this.mModel.textColor.length() > 0) {
                this.paint.setColor(Color.parseColor(this.mModel.textColor));
            }

            if (this.mModel.textSize != null && this.mModel.textSize.length() > 0) {
                this.paint.setTextSize((float) EditUtil.absoluteValue(Integer.parseInt(this.mModel.textSize)));
            }
        } else {
            // LogUtils.e("DpadButtonView", String.format(Locale.ENGLISH, "mode:%s is not handled.", c0012a));
        }
    }

    @Override
    public void layoutView(int left, int top, int suggestedWidth, int suggestedHeight) {
        super.layout(0, 0, 2 * this.mOuterRadius, 2 * this.mOuterRadius);
        this.mCenterX = this.getWidth() / 2;
        this.mCenterY = this.getHeight() / 2;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (this.mModel.buttonList != null && this.mModel.buttonList.size() == 4) {
            super.onDraw(canvas);
        } else {
            // TLog.e("DpadButtonView", "button list is empty!");
        }
    }
}
