package com.cloudpc.keyboard.view;


import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.utils.EditUtil;

import java.util.List;

// C0048e
public class BaseEditView extends RelativeLayout {

    private static final String TAG = "BaseEditView";
    public BaseEditView.OnEditListener mEditListener;
    protected RelativeLayout mTitleView;
    protected TextView mTitleTextView;
    private boolean isInited;

    public BaseEditView(Context context) {
        this(context, null, 0);
    }

    public BaseEditView(Context context, AttributeSet attrs) {
        this(context, null, 0);
    }

    public BaseEditView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setBackgroundColor(Color.TRANSPARENT);
    }

    public interface OnEditListener {
        void onFinishEdit(boolean isChanged, List<BaseButtonModel> var2);
    }

    public void setOnEditListener(OnEditListener onEditListener) {
        this.mEditListener = onEditListener;
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (!this.isInited) {
            this.isInited = true;

            if (EditUtil.editorParentViewWidth != (float) this.getWidth()) {
                EditUtil.editorParentViewWidth = (float) this.getWidth();
                EditUtil.pixelPerUIPoint = (float) this.getWidth() / 1920.0F;
                // TLog.d("BaseEditView", "editorParentViewWidth：" + this.getWidth() + " pixelPerUIPoint:" + EditUtil.pixelPerUIPoint);
            }

            Context context = getContext();

            RelativeLayout titleView = new RelativeLayout(getContext());
            LayoutParams titleViewLp = new LayoutParams(LayoutParams.MATCH_PARENT, EditUtil.absoluteValue(120));
            titleViewLp.addRule(10, 1);
            titleViewLp.addRule(9, 1);

            titleView.setLayoutParams(titleViewLp);
            titleView.setBackgroundColor(Color.argb(102, 0, 0, 0));

            ImageView returnBtn = new ImageView(context);
            returnBtn.setImageResource(getResources().getIdentifier("tcg_edit_return", "drawable", getContext().getApplicationInfo().packageName));
            returnBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(60), EditUtil.absoluteValue(60));
            layoutParams2.addRule(10, 1);
            layoutParams2.addRule(9, 1);
            layoutParams2.topMargin = EditUtil.absoluteValue(30);
            layoutParams2.leftMargin = EditUtil.absoluteValue(30);
            returnBtn.setOnClickListener(v -> onReturnClicked());

            titleView.addView(returnBtn, layoutParams2);

            this.mTitleTextView = new TextView(context);
            RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(900), EditUtil.absoluteValue(60));
            layoutParams3.addRule(10, 1);
            layoutParams3.addRule(9, 1);
            layoutParams3.topMargin = EditUtil.absoluteValue(40);
            layoutParams3.leftMargin = EditUtil.absoluteValue(110);
            this.mTitleTextView.setTextColor(Color.parseColor("#F4F4F4"));
            this.mTitleTextView.setTextSize(0, EditUtil.absoluteValue(36));
            this.mTitleTextView.setGravity(3);
            this.mTitleTextView.setIncludeFontPadding(false);
            this.mTitleTextView.setLayoutParams(layoutParams3);
            titleView.addView(this.mTitleTextView, 0);
            this.mTitleView = titleView;

            addView(titleView);
            createSubviews();
        }

        layoutSubviews();
    }

    public void setTitleContent(String str) {
        this.mTitleTextView.setText(str);
        this.mTitleView.requestLayout();
    }

    protected void createSubviews() {
        // TLog.d("BaseEditView", "createSubviews");
    }

    protected void layoutSubviews() {
        // TLog.d("BaseEditView", "layoutSubviews");
    }

    protected void onReturnClicked() {
        // TLog.d("BaseEditView", "onReturn");
    }

    protected void addSaveButton(OnClickListener saveBtnClickListener) {
        MenuButtonView mSaveBtn = new MenuButtonView(this.getContext(), "保存");
        mSaveBtn.setBackgroundColor(Color.parseColor("#FF2684FF"));
        mSaveBtn.setStrokeWidth(0.0F);
        LayoutParams saveBtnLp = new LayoutParams(EditUtil.absoluteValue(160), EditUtil.absoluteValue(72));
        saveBtnLp.addRule(10, 1);
        saveBtnLp.addRule(11, 1);
        saveBtnLp.topMargin = EditUtil.absoluteValue(24);
        saveBtnLp.rightMargin = EditUtil.absoluteValue(30);
        this.mTitleView.addView(mSaveBtn, saveBtnLp);
        mSaveBtn.setOnClickListener(saveBtnClickListener);
    }

    protected void addMenuButton(OnClickListener saveBtnClickListener) {
        this.addSaveButton(saveBtnClickListener);
        LayoutParams deleteBtnLp = new LayoutParams(EditUtil.absoluteValue(160), EditUtil.absoluteValue(72));
        deleteBtnLp.addRule(10, 1);
        deleteBtnLp.addRule(11, 1);
        deleteBtnLp.topMargin = EditUtil.absoluteValue(24);
        deleteBtnLp.rightMargin = EditUtil.absoluteValue(220);
        MenuButtonView deleteBtn = new MenuButtonView(this.getContext(), "删除按钮");
        this.mTitleView.addView(deleteBtn, deleteBtnLp);
        deleteBtn.setOnClickListener(new DeleteBtnOnClickListener());
    }

    private class DeleteBtnOnClickListener implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            if (mEditListener != null) {
                mEditListener.onFinishEdit(true, null);
            }
        }
    }
}
