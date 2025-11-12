package com.cloudpc.editor;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.model.StickButtonModel;
import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.view.BaseEditView;
import com.cloudpc.keyboard.view.MenuButtonView;
import com.cloudpc.view.AddButtonView;
import com.cloudpc.view.DpadButtonEditorView;
import com.cloudpc.view.EditorButton;
import com.cloudpc.view.NormalButtonEditorView;
import com.cloudpc.view.StickButtonEditorView;
import com.cloudpc.view.SublineView;

import java.util.ArrayList;
import java.util.List;

// C0006g
public class GamepadEditor extends BaseEditView {

    private String TAG = GamepadEditor.class.getSimpleName();

    public final List<EditorButton> mButtonList;
    public List<BaseButtonModel> mModelList;
    private MenuButtonView mAddBtn;
    private FrameLayout mSelectTypeView;
    private AddButtonView mAddButtonView;
    private SublineView mSubline;

    public GamepadEditor(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mButtonList = new ArrayList<>();
        mModelList = new ArrayList<>();
    }

    @Override
    protected void layoutSubviews() {
        super.layoutSubviews();
        for (EditorButton editorButton : mButtonList) {
            editorButton.layoutView(getWidth(), getHeight());
        }
    }

    @Override
    protected void createSubviews() {
        mSubline = new SublineView(getContext());
        addView(mSubline);

        createMenu();

        addSaveButton(v -> {
            if (mEditListener != null) {
                ArrayList<BaseButtonModel> baseButtonModels = new ArrayList<>();
                for (EditorButton editorButton : mButtonList) {
                    baseButtonModels.add(editorButton.model);
                }
                mEditListener.onFinishEdit(true, baseButtonModels);
            }
        });

        createButtonWithModels();
    }

    private void createMenu() {
        this.mAddBtn = new MenuButtonView(getContext(), "添加按钮");
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(160), EditUtil.absoluteValue(72));
        layoutParams.addRule(10, 1);
        layoutParams.addRule(11, 1);
        layoutParams.topMargin = EditUtil.absoluteValue(24);
        layoutParams.rightMargin = EditUtil.absoluteValue(220);
        this.mTitleView.addView(this.mAddBtn, layoutParams);
        this.mAddBtn.setOnClickListener(v -> {
            mAddBtn.setSelected(!mAddBtn.isSelected);
            if (mAddBtn.isSelected) {
                mSelectTypeView.setVisibility(View.VISIBLE);
            } else {
                mSelectTypeView.setVisibility(View.INVISIBLE);
            }
        });

        // --------------------------------------------------------------------------------------------------

        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(160), EditUtil.absoluteValue(72));
        layoutParams2.addRule(10, 1);
        layoutParams2.addRule(11, 1);
        layoutParams2.topMargin = EditUtil.absoluteValue(24);
        layoutParams2.rightMargin = EditUtil.absoluteValue(410);
        MenuButtonView clearButton = new MenuButtonView(getContext(), "清空布局");
        clearButton.setOnClickListener(v -> {
            if (mButtonList != null && mButtonList.size() > 0) {
                for (EditorButton editorButton : mButtonList) {
                    GamepadEditor.this.removeView(editorButton);
                }

                mButtonList.clear();
                mModelList.clear();
            }
            resetAllSubviews();
        });
        this.mTitleView.addView(clearButton, layoutParams2);

        // --------------------------------------------------------------------------------------------------
        setTitleContent("拖动改变按钮位置，点击改变按钮大小");

        this.mSelectTypeView = new FrameLayout(getContext());
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(EditUtil.absoluteValue(650), EditUtil.absoluteValue(132));
        layoutParams3.addRule(10, 1);
        layoutParams3.addRule(9, 1);
        layoutParams3.topMargin = EditUtil.absoluteValue(150);
        layoutParams3.leftMargin = EditUtil.absoluteValue(1200);
        this.mSelectTypeView.setBackgroundColor(Color.parseColor("#66000000"));
        addView(this.mSelectTypeView, layoutParams3);

        MenuButtonView mouseBtn = new MenuButtonView(getContext(), "鼠标及摇杆", 30, 30, 210, 72);
        this.mSelectTypeView.addView(mouseBtn);
        mouseBtn.setOnClickListener(v -> gotoAddButtonView(1));

        MenuButtonView keyboardBtn = new MenuButtonView(getContext(), "键盘", 270, 30, 160, 72);
        this.mSelectTypeView.addView(keyboardBtn);
        keyboardBtn.setOnClickListener(v -> gotoAddButtonView(0));

        MenuButtonView xboxBtn = new MenuButtonView(getContext(), "手柄", 460, 30, 160, 72);
        this.mSelectTypeView.addView(xboxBtn);
        xboxBtn.setOnClickListener(v -> gotoAddButtonView(2));

        mSelectTypeView.setVisibility(View.INVISIBLE);
        mAddBtn.setSelected(false);
    }

    private void createButtonWithModels() {
        if (mModelList != null) {
            for (BaseButtonModel baseButtonModel : mModelList) {
                addNewButton(baseButtonModel, false);
            }
        }
    }

    @Override
    protected void onReturnClicked() {
        if (mEditListener != null) {
            mEditListener.onFinishEdit(false, null);
        }
    }

    private void addNewButton(BaseButtonModel model, boolean updateModeList) {
        EditorButton editorButton = new EditorButton(getContext(), model.clone());
        editorButton.setOnClickListener(view -> {
            if (view instanceof EditorButton) {
                gotoEditButton((EditorButton) view);
            }
        });

        addView(editorButton, mButtonList.size());
        this.mButtonList.add(editorButton);
        editorButton.layoutView(getWidth(), getHeight());

        if (updateModeList) {
            mModelList.add(model);
        }
    }

    private void hideSubviews(boolean hideButtons) {
        this.mTitleView.setVisibility(View.INVISIBLE);
        this.mAddBtn.setSelected(false);
        this.mSubline.setVisibility(View.INVISIBLE);
        if (this.mSelectTypeView != null) {
            this.mSelectTypeView.setVisibility(View.INVISIBLE);
        }

        if (this.mAddButtonView != null) {
            this.mAddButtonView.setVisibility(View.INVISIBLE);
        }

        if (this.mButtonList != null) {
            if (hideButtons) {
                for (EditorButton editorButton : mButtonList) {
                    editorButton.setVisibility(View.INVISIBLE);
                }
            }
        }
    }

    public final void resetAllSubviews() {
        this.mTitleView.setVisibility(View.VISIBLE);
        this.mSubline.setVisibility(View.VISIBLE);
        this.mAddBtn.setSelected(false);
        if (mSelectTypeView != null) {
            mSelectTypeView.setVisibility(View.INVISIBLE);
        }

        if (mAddButtonView != null) {
            mAddButtonView.setVisibility(View.INVISIBLE);
        }

        if (this.mButtonList != null) {
            for (EditorButton editorButton : mButtonList) {
                editorButton.setVisibility(View.VISIBLE);
            }
        }
    }

    public void gotoAddButtonView(int buttonType) {
        if (mAddButtonView != null) {
            removeView(mAddButtonView);
            mAddButtonView = null;
        }

        AddButtonView addButtonView = new AddButtonView(getContext(), buttonType);
        this.mAddButtonView = addButtonView;
        addButtonView.setOnEditListener(new OnEditListener() {
            @Override
            public void onFinishEdit(boolean isChanged, List<BaseButtonModel> list) {
                if (list == null) {
                    resetAllSubviews();
                } else if (list.size() > 0) {
                    addNewButton(list.get(0), true);
                }
            }
        });

        addView(mAddButtonView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        hideSubviews(false);
        mAddButtonView.setVisibility(View.VISIBLE);
    }

    private void gotoEditButton(final EditorButton button) {
        BaseEditView editView = null;
        if (button.model instanceof NormalButtonModel) {
            editView = new NormalButtonEditorView(this.getContext(), (NormalButtonModel) button.model, button.model.description);
        } else if (button.model instanceof DpadButtonModel) {
            editView = new DpadButtonEditorView(this.getContext(), button.model);
        } else if (button.model instanceof StickButtonModel) {
            editView = new StickButtonEditorView(this.getContext(), button.model);
        }

        if (editView != null) {
            BaseEditView finalEditView = editView;
            editView.setOnEditListener((var1, list) -> {
                GamepadEditor.this.removeView(finalEditView);
                BaseButtonModel baseButtonModel = null;
                if (list != null && list.size() > 0) {
                    baseButtonModel = list.get(0);
                }

                if (var1) {
                    GamepadEditor.this.removeView(button);
                    GamepadEditor.this.mModelList.remove(button.model);
                    GamepadEditor.this.mButtonList.remove(button);
                    if (baseButtonModel != null) {
                        GamepadEditor.this.addNewButton(baseButtonModel, true);
                    }
                }

                resetAllSubviews();
            });
            editView.setLayoutParams(new RelativeLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            hideSubviews(true);
            addView(editView);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
//        return super.onTouchEvent(event);
        return true;
    }
}
