package com.cloudpc.editor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cloudpc.keyboard.tcrgamepad.IGamepadTouchDelegate;
import com.cloudpc.keyboard.tcrgamepad.button.IBaseButton;
import com.cloudpc.keyboard.model.BaseButtonModel;
import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;

import java.util.ArrayList;
import java.util.List;

// C0010j
public class VirtualGamepad extends FrameLayout {

    public List<BaseButtonModel> modelList;
    private List<IBaseButton> buttonList;
    private boolean isInited;
    private IBaseButton.OnInstructionListener instructionListener;
    private IGamepadTouchDelegate mTouchDelegate;
    public boolean hasGamepadButton;

    public VirtualGamepad(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.isInited = false;
        this.hasGamepadButton = false;

        setClipChildren(false);
        setBackgroundColor(Color.TRANSPARENT);

        initTouchDelegate(context);

        this.modelList = new ArrayList<>();
        this.buttonList = new ArrayList<>();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initTouchDelegate(Context context) {
        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setOnTouchListener((view, event) ->
                mTouchDelegate != null && mTouchDelegate.onTouch(view, event)
        );
        this.addView(frameLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (!isInited) {
            if (EditUtil.editorParentViewWidth != (float) this.getWidth()) {
                EditUtil.editorParentViewWidth = (float) this.getWidth();
                EditUtil.pixelPerUIPoint = (float) this.getWidth() / 1920.0F;
            }

            if (this.modelList != null) {
                int index = 1;
                for (BaseButtonModel baseButtonModel : modelList) {
                    IBaseButton button = EditFactory.createButton(this.getContext(), baseButtonModel);
                    if (button != null) {
                        if (instructionListener != null) {
                            button.setOnInstructionListener(instructionListener);
                        }

                        if (baseButtonModel instanceof DpadButtonModel) {
                            addView((View) button, 1);
                        } else {
                            addView((View) button, index);
                        }
                        index++;
                        this.buttonList.add(button);
                    }
                }
            }
            this.isInited = true;
        }

        for (IBaseButton iBaseButton : buttonList) {
            iBaseButton.layoutView(0, 0, getWidth(), getHeight());
        }
    }

    public void setOnInstructionListener(IBaseButton.OnInstructionListener instructionListener) {
        this.instructionListener = instructionListener;
    }

    public void setGamePadTouchDelegate(IGamepadTouchDelegate iGamepadTouchDelegate) {
        this.mTouchDelegate = iGamepadTouchDelegate;
    }
}
