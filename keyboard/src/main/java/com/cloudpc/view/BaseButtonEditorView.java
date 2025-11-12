package com.cloudpc.view;

import android.content.Context;

import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.view.BaseEditView;

import java.util.Collections;

// C0044c
public class BaseButtonEditorView extends BaseEditView {

    private EditorButton mEditButton;
    private BaseButtonModel origModel;


    public BaseButtonEditorView(Context context, BaseButtonModel baseButtonModel) {
        super(context);
        this.mEditButton = new EditorButton(context, baseButtonModel);
        addView(this.mEditButton);
        this.origModel = baseButtonModel.clone();
    }

    @Override
    protected void onReturnClicked() {
        if (this.mEditListener != null) {
            this.mEditListener.onFinishEdit(false, null);
        }
    }

    @Override
    protected void createSubviews() {
        addMenuButton(v -> {
            if (mEditListener != null) {
                mEditListener.onFinishEdit(true, Collections.singletonList(mEditButton.model));
            }
        });

        EditSeekBar editSeekBar = new EditSeekBar(getContext());
        addView(editSeekBar);
        editSeekBar.setProgressListener(new EditSeekBar.IProgressListener() {
            public void onProgressChange(float f) {
                changeButtonSize(f);
            }
        });
    }

    @Override
    protected void layoutSubviews() {
        this.mEditButton.layoutView(getWidth(), getHeight());
        int width = (getWidth() - this.mEditButton.getWidth()) / 2;
        int height = (getHeight() - this.mEditButton.getHeight()) / 2;
        mEditButton.layout(width, height, mEditButton.getWidth() + width, this.mEditButton.getHeight() + height);
    }

    private void changeButtonSize(float f) {
        int absoluteFloatValue = (int) EditUtil.absoluteFloatValue(this.origModel.width, (float) getWidth());
        float f2 = 0.5f + f;
        if (f > 0.500001d) {
            f2 = f * 2.0f;
        }

        BaseButtonModel clone = this.origModel.clone();

        String pixelPercentString = EditUtil.pixelPercentString((f2 * absoluteFloatValue) / getWidth());
        clone.width = pixelPercentString;
        clone.height = pixelPercentString;
        removeView(this.mEditButton);

        this.mEditButton = new EditorButton(getContext(), clone);
        addView(this.mEditButton);
        layoutSubviews();
    }
}
