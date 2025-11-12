package com.cloudpc.view;

import android.content.Context;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import com.cloudpc.keyboard.model.NormalButtonViewModel;
import com.cloudpc.keyboard.view.DpadButtonView;
import com.cloudpc.keyboard.view.StickButtonView;
import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.model.StickButtonModel;
import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.view.IBaseButtonView;
import com.cloudpc.keyboard.view.NormalButtonView;

import java.util.Locale;

// C0061j
public class EditorButton extends ViewGroup {

    private static final String TAG = "EditorButton";
    private IBaseButtonView buttonView;
    public boolean canMove;
    private boolean isMoveAction;
    private int mLastCenterX;
    private int mLastCenterY;
    private int minMoveActionPixel;
    public BaseButtonModel model;
    private int parentHeight;
    private int parentWidth;

    public EditorButton(Context context, BaseButtonModel model) {
        super(context);
        this.canMove = true;
        this.mLastCenterX = 0;
        this.mLastCenterY = 0;
        this.parentWidth = 1920;
        this.parentHeight = 1080;
        this.isMoveAction = false;
        this.minMoveActionPixel = 2;
        this.model = model.clone();

        if (model instanceof NormalButtonModel) {
            NormalButtonViewModel normalViewModel = ((NormalButtonModel) model).normalViewModel;
            String description = model.description;
            this.buttonView = new NormalButtonView(context, normalViewModel, description);
        } else if (model instanceof DpadButtonModel) {
            this.buttonView = new DpadButtonView(context, (DpadButtonModel) model);
        } else if (model instanceof StickButtonModel) {
            this.buttonView = new StickButtonView(context, (StickButtonModel) model);
        } else {
            Log.e(TAG, String.format(Locale.ENGLISH, "mode:%s is not handled.", model));
        }

        setClipChildren(false);
        if (this.buttonView != null) {
            addView((View) this.buttonView, new ViewGroup.MarginLayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
    }

    public void layoutView(int width, int height) {
        if (this.model != null) {
            this.minMoveActionPixel = EditUtil.absoluteValue(2);

            this.parentWidth = width;
            this.parentHeight = height;

            int left = (int) EditUtil.absoluteFloatValue(this.model.left, width);
            int top = (int) EditUtil.absoluteFloatValue(this.model.top, (float) height);
            int right = ((int) EditUtil.absoluteFloatValue(this.model.width, width)) + left;
            int bottom = ((int) EditUtil.absoluteFloatValue(this.model.height, width)) + top;

            layout(left, top, right, bottom);
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        this.buttonView.layoutView(0, 0, getWidth(), getHeight());
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                this.mLastCenterX = (int) motionEvent.getRawX();
                this.mLastCenterY = (int) motionEvent.getRawY();
                this.isMoveAction = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (canMove) {
                    int rawX = (int) motionEvent.getRawX();
                    int rawY = (int) motionEvent.getRawY();
                    int left = getLeft() + (rawX - this.mLastCenterX);
                    int top = getTop() + (rawY - this.mLastCenterY);
                    int max = Math.max(Math.min(left, this.parentWidth - getWidth()), 0);
                    int max2 = Math.max(Math.min(top, this.parentHeight - getHeight()), 0);

                    if (max != getLeft() || max2 == getTop()) {
                        if (Math.abs(rawX - this.mLastCenterX) >= this.minMoveActionPixel || Math.abs(rawY - this.mLastCenterY) >= this.minMoveActionPixel) {
                            this.isMoveAction = true;
                        }
                        layout(max, max2, max + getWidth(), max2 + getHeight());
                        this.mLastCenterX = rawX;
                        this.mLastCenterY = rawY;
                        this.model.left = EditUtil.pixelPercentString(((float) max) / ((float) this.parentWidth));
                        this.model.top = EditUtil.pixelPercentString(((float) max2) / ((float) this.parentHeight));
                    }
                }

                break;
        }


        return super.onTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public boolean performClick() {
        if (this.isMoveAction) {
            return false;
        }
        return super.performClick();
    }
}
