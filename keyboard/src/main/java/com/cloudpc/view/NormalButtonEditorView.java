package com.cloudpc.view;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.ItemTouchHelper;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;
import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.view.BaseEditView;
import com.cloudpc.keyboard.view.MenuButtonView;

import java.util.Collections;
import java.util.List;
import java.util.Random;

// C0067n
public class NormalButtonEditorView extends BaseEditView {

    private static final String TAG = "TCGNormalButtonEditView";

    public EditorButton mEditButton;
    public MenuButtonView mHoldBtn;
    public MenuButtonView mInstantBtn;
    public TextView mNameTxt;
    public String description;
    public MenuButtonView mNormalBtn;
    public ButtonRenameView mRenameView;
    public final NormalButtonModel origModel;

    public NormalButtonEditorView(Context context, NormalButtonModel normalButtonModel) {
        this(context, normalButtonModel, "");
    }

    public NormalButtonEditorView(Context context, NormalButtonModel normalButtonModel, String description) {
        super(context);
        this.description = description;
        mEditButton = new EditorButton(context, normalButtonModel);
        addView(mEditButton);
        origModel = (NormalButtonModel) normalButtonModel.clone();
    }

    @Override
    protected void layoutSubviews() {
        // LogUtils.d("TCGNormalButtonEditView", "layoutSubviews");
        this.mEditButton.layoutView(getWidth(), getHeight());
        int width = (getWidth() - this.mEditButton.getWidth()) / 2;
        int height = (getHeight() - this.mEditButton.getHeight()) / 2;
        mEditButton.layout(width, height, width + mEditButton.getWidth(), height + this.mEditButton.getHeight());
    }

    protected void onReturnClicked() {
        if (this.mEditListener != null) {
            this.mEditListener.onFinishEdit(false, (List<BaseButtonModel>) null);
        }
    }

    public void updateClickMode() {
        this.mNormalBtn.setSelected(false);
        this.mInstantBtn.setSelected(false);
        this.mHoldBtn.setSelected(false);

        String str = ((NormalButtonModel) this.mEditButton.model).clickMode;
        if (IBaseButton.ClickMode.NORMAL.getName().equals(str)) {
            this.mNormalBtn.setSelected(true);
        } else if (IBaseButton.ClickMode.INSTANT.getName().equals(str)) {
            this.mInstantBtn.setSelected(true);
        } else if (IBaseButton.ClickMode.HOLD.getName().equals(str)) {
            this.mHoldBtn.setSelected(true);
        }
    }

    @Override
    protected void createSubviews() {
        super.createSubviews();
        createMenu();

        updateClickMode();

        createRenameView();

        EditSeekBar editSeekBar = new EditSeekBar(getContext(), null);
        addView(editSeekBar);
        editSeekBar.setProgressListener(new EditSeekBar.IProgressListener() {
            @Override
            public void onProgressChange(float f) {
                changeButtonSize(f);
            }
        });
    }

    private void createMenu() {
        this.mNameTxt = new TextView(getContext());
        this.mNameTxt.setTextSize(0, (float) EditUtil.absoluteValue(36));
        this.mNameTxt.setTextColor(Color.parseColor("#FFF4F4F4"));
        this.mNameTxt.setGravity(Gravity.CENTER);
        this.mNameTxt.setPaddingRelative(0, 5, 0, 5);

        if (TextUtils.isEmpty(description)) {
            if (this.origModel.normalViewModel.textContent != null) {
                this.mNameTxt.setText(this.origModel.normalViewModel.textContent);
            }
        } else {
            this.mNameTxt.setText(description);
        }

        LayoutParams layoutParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT);
        layoutParams.addRule(10);
        layoutParams.addRule(9);
        layoutParams.setMargins(EditUtil.absoluteValue(100), 0, 0, 0);
        int nextInt = new Random().nextInt(1000) + 6000;
        this.mNameTxt.setId(nextInt);
        this.mTitleView.addView(this.mNameTxt, layoutParams);

        // tcg_edit_rename
        ImageView imageView = new ImageView(getContext());
        imageView.setImageResource(EditUtil.getResourceId(this, "tcg_edit_rename"));
        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        LayoutParams layoutParams2 = new LayoutParams(EditUtil.absoluteValue(40), EditUtil.absoluteValue(40));
        layoutParams2.addRule(10);
        layoutParams2.addRule(1, nextInt);
        int i = nextInt + 1;
        imageView.setId(i);
        layoutParams2.setMargins(EditUtil.absoluteValue(25), EditUtil.absoluteValue(40), 0, 0);
        imageView.setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                addView(mRenameView);
            }
        });
        this.mTitleView.addView(imageView, layoutParams2);

        this.mInstantBtn = new MenuButtonView(getContext(), "单击模式");
        this.mInstantBtn.setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                changeClickMode(IBaseButton.ClickMode.INSTANT);
            }
        });
        LayoutParams layoutParams3 = new LayoutParams(EditUtil.absoluteValue((int) ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION), EditUtil.absoluteValue(72));
        layoutParams3.addRule(10);
        layoutParams3.addRule(1, i);
        int instantBtnId = i + 1;
        this.mInstantBtn.setId(instantBtnId);
        layoutParams3.setMargins(EditUtil.absoluteValue(80), EditUtil.absoluteValue(24), 0, 0);
        this.mTitleView.addView(this.mInstantBtn, layoutParams3);

        mNormalBtn = new MenuButtonView(getContext(), "普通模式");
        mNormalBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeClickMode(IBaseButton.ClickMode.NORMAL);
            }
        });
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(200), EditUtil.absoluteValue(72));
        layoutParams4.addRule(10);
        layoutParams4.addRule(1, instantBtnId);
        int normalBtnId = instantBtnId + 1;
        this.mNormalBtn.setId(normalBtnId);
        layoutParams4.setMargins(0, EditUtil.absoluteValue(24), 0, 0);
        this.mTitleView.addView(this.mNormalBtn, layoutParams4);


        this.mHoldBtn = new MenuButtonView(getContext(), "锁定模式");
        this.mHoldBtn.setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                changeClickMode(IBaseButton.ClickMode.HOLD);
            }
        });
        LayoutParams layoutParams5 = new LayoutParams(EditUtil.absoluteValue(200), EditUtil.absoluteValue(72));
        layoutParams5.addRule(10);
        layoutParams5.addRule(1, normalBtnId);
        this.mHoldBtn.setId(normalBtnId + 1);
        layoutParams5.setMargins(0, EditUtil.absoluteValue(24), 0, 0);
        this.mTitleView.addView(this.mHoldBtn, layoutParams5);

        addMenuButton(new OnClickListener() {
            public void onClick(View view) {
                if (mEditListener != null) {
                    mEditListener.onFinishEdit(true, Collections.singletonList(mEditButton.model));
                }
            }
        });
    }

    private void createRenameView() {
        mRenameView = new ButtonRenameView(getContext(), this.origModel, str -> {
            removeView(mRenameView);
            changeButtonName(str);
        });
    }

    private void changeButtonSize(float f) {
        int absoluteFloatValue = (int) EditUtil.absoluteFloatValue(this.origModel.width, (float) getWidth());
        float f2 = 0.5f + f;
        if (((double) f) > 0.500001d) {
            f2 = 2.0f * f;
        }
        NormalButtonModel normalButtonModel = (NormalButtonModel) this.mEditButton.model.clone();
        normalButtonModel.width = EditUtil.pixelPercentString(((float) ((int) (((float) absoluteFloatValue) * f2))) / ((float) getWidth()));
        normalButtonModel.height = EditUtil.pixelPercentString(((float) ((int) (f2 * ((float) ((int) EditUtil.absoluteFloatValue(this.origModel.height, (float) getWidth())))))) / ((float) getWidth()));
        removeView(this.mEditButton);
        this.mEditButton = new EditorButton(getContext(), normalButtonModel);
        addView(this.mEditButton);
        layoutSubviews();
    }

    private void changeClickMode(IBaseButton.ClickMode clickMode) {
        ((NormalButtonModel) this.mEditButton.model).clickMode = clickMode.getName();
        updateClickMode();
    }

    private void changeButtonName(String str) {
        if (str == null || str.length() == 0) {
            str = "";
        }
        if (!((NormalButtonModel) this.mEditButton.model).normalViewModel.textContent.equals(str)) {
            NormalButtonModel normalButtonModel = (NormalButtonModel) this.mEditButton.model.clone();
//            String oldTextContent = normalButtonModel.normalViewModel.textContent;
//            String[] split = oldTextContent.split("\r\n");

            // 如果 solit = 1, 则代表没有设置描述文字
//            if (str.isEmpty()) {
//                if (split.length == 1) {
//                    normalButtonModel.normalViewModel.textContent = split[0];
//                } else if (split.length == 2) {
//                    normalButtonModel.normalViewModel.textContent = split[1];
//                } else {
//                    normalButtonModel.normalViewModel.textContent = str;
//                }
//            } else {
//                if (split.length == 1) {
//                    normalButtonModel.normalViewModel.textContent = str + "\r\n" + split[0];
//                } else if (split.length == 2) {
//                    normalButtonModel.normalViewModel.textContent = str + "\r\n" + split[1];
//                } else {
//                    normalButtonModel.normalViewModel.textContent = str;
//                }
//
//                normalButtonModel.description = str;
//            }

            normalButtonModel.description = str;

            if (str.isEmpty()) {
                this.mNameTxt.setText(normalButtonModel.normalViewModel.textContent);
            } else {
                this.mNameTxt.setText(str);
            }

            removeView(this.mEditButton);
            this.mEditButton = new EditorButton(getContext(), normalButtonModel);
            addView(this.mEditButton);
            layoutSubviews();
        }
    }
}
