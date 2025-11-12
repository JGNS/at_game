package com.cloudpc.keyboard.tcrgamepad.button;

import android.content.Context;
import android.text.TextUtils;
import android.view.MotionEvent;

import com.cloudpc.keyboard.model.DpadButtonModel;
import com.cloudpc.keyboard.model.NormalButtonModel;
import com.cloudpc.keyboard.utils.EditFactory;
import com.cloudpc.keyboard.utils.EditUtil;
import com.cloudpc.keyboard.view.DpadButtonView;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class DpadButton extends CompoundButton {

    private static String TAG = DpadButton.class.getSimpleName();

    private static final float[] subAngleList = {0.5235988f, 1.5707964f, 2.0943952f, 3.1415927f, 3.6651917f, 4.712389f, 5.2359877f, 6.2831855f};

    private final DpadButtonModel mModel;
    private int touchIndex = -1;
    private int touchBtnA = -1;
    private int touchBtnB = -1;

    public DpadButton(Context context, DpadButtonModel model) {
        super(context);
        this.mModel = model;
        if (mModel != null) {
            this.setClipChildren(false);
            this.mButtonView = new DpadButtonView(context, model);
            if (model.buttonList != null && model.buttonList.size() == 4) {
                this.addView(this.mButtonView);
            }
        }
    }

    private int calcVaildIndex(float sideX, float sideY) {
        float angle;
        if ((double) Math.abs(sideX) <= 1.0E-5D) {
            angle = (double) sideY < 1.0E-5D ? 0.0F : 3.1415927F;
        } else {
            angle = (float) (Math.atan((double) (sideY / sideX)) + (double) ((double) sideX >= 1.0E-5D ? 1.5707964F : 4.712389F));
        }

        angle = (float) ((double) angle + (double) subAngleList[0] / 2.0D);
        angle = angle >= 6.2831855F ? angle - 6.2831855F : angle;

        for (int i = 0; i < subAngleList.length; ++i) {
            if (angle < subAngleList[i]) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public void onLayout(boolean changed, int l, int t, int r, int b) {
        this.mButtonView.layoutView(0, 0, this.getWidth(), this.getHeight());
    }

    @Override
    public void layoutView(int left, int top, int suggestedWidth, int suggestedHeight) {
        left = (int) EditUtil.absoluteFloatValue(this.mModel.left, (float) suggestedWidth);
        top = (int) EditUtil.absoluteFloatValue(this.mModel.top, (float) suggestedHeight);
        int width = (int) EditUtil.absoluteFloatValue(this.mModel.width, (float) suggestedWidth);
        int height = (int) EditUtil.absoluteFloatValue(this.mModel.height, (float) suggestedWidth);
        this.layout(left, top, left + width, top + height);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action != 0) {
            return super.dispatchTouchEvent(event);
        } else {
            float touchX = event.getX();
            float touchY = event.getY();
            float centerX = (float) this.mButtonView.mCenterX;
            float centerY = (float) this.mButtonView.mCenterY;
            float sideX = touchX - centerX;
            float sideY = touchY - centerY;
            int radius = (int) Math.sqrt(Math.pow((double) sideX, 2.0D) + Math.pow((double) sideY, 2.0D));
            if (radius < this.mButtonView.mOuterRadius) {
                this.onTouchEvent(event);
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                this.mButtonView.setInnerCenter((int) event.getX(), (int) event.getY());
                this.mButtonView.setPressedStatus(true);
                float touchX = event.getX();
                float touchY = event.getY();
                float sideX = (float) ((double) touchX - (double) this.getWidth() / 2.0D);
                float sideY = (float) ((double) touchY - (double) this.getHeight() / 2.0D);
                float radius = (float) Math.sqrt(Math.pow((double) sideX, 2.0D) + Math.pow((double) sideY, 2.0D));
                if (radius > (float) this.mButtonView.mInnerRadius) {
                    this.updateIndex(this.calcVaildIndex(sideX, sideY));
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                this.mButtonView.setPressedStatus(false);
                this.updateIndex(-1);
                break;
            case MotionEvent.ACTION_MOVE:
                this.touchMove(event);
                break;
            default:
                // TLog.d("TCGDpadButton", "do not handle on touch event:" + event);
        }
        return true;
    }

    protected void onTouchMove(float newX, float newY, float centerX, float centerY, float sideX, float sideY, float angle, float radius) {
        if (radius > (float) this.mButtonView.mOuterRadius) {
            newX = (float) ((double) centerX + Math.sin((double) angle) * (double) this.mButtonView.mOuterRadius);
            newY = (float) ((double) centerY - Math.cos((double) angle) * (double) this.mButtonView.mOuterRadius);
        }

        this.mButtonView.setInnerCenter((int) newX, (int) newY);
        if (radius < (float) this.mButtonView.mInnerRadius) {
            this.updateIndex(-1);
        } else {
            this.updateIndex(this.calcVaildIndex(sideX, sideY));
        }
    }

    private void updateIndex(int newIndex) {
        if (this.mListener != null) {
            if (this.touchIndex != newIndex) {
                int indexA = -1;
                int indexB = -1;
                if (newIndex >= 0) {
                    indexA = newIndex / 2;
                    indexB = newIndex % 2 > 0 ? indexA + 1 : -1;
                    indexB = indexB >= 4 ? 0 : indexB;
                }

                JsonArray array = this.instructionArray(indexA, indexB);
                this.touchBtnA = indexA;
                this.touchBtnB = indexB;
                this.touchIndex = newIndex;
                if (array.size() > 0) {
                    JsonObject object = new JsonObject();
                    object.addProperty("type", "key_seq");
                    object.add("keys", array);
                    this.mListener.onSend(object.toString());
                }
            }
        }
    }

    private JsonArray instructionArray(int indexA, int indexB) {
        JsonArray array = new JsonArray();
        String instruction;
        if (this.touchBtnA >= 0 && this.touchBtnA != indexA && this.touchBtnA != indexB) {
            instruction = EditFactory.getClickInstruction(((NormalButtonModel) this.mModel.buttonList.get(this.touchBtnA)).key, false);
            if (!TextUtils.isEmpty(instruction)) {
                array.add(instruction);
            }
        }

        if (this.touchBtnB >= 0 && this.touchBtnB != indexA && this.touchBtnB != indexB) {
            instruction = EditFactory.getClickInstruction(((NormalButtonModel) this.mModel.buttonList.get(this.touchBtnB)).key, false);
            if (!TextUtils.isEmpty(instruction)) {
                array.add(instruction);
            }
        }

        if (indexA >= 0 && indexA != this.touchBtnA && indexA != this.touchBtnB) {
            instruction = EditFactory.getClickInstruction(((NormalButtonModel) this.mModel.buttonList.get(indexA)).key, true);
            if (!TextUtils.isEmpty(instruction)) {
                array.add(instruction);
            }
        }

        if (indexB >= 0 && indexB != this.touchBtnA && indexB != this.touchBtnB) {
            instruction = EditFactory.getClickInstruction(((NormalButtonModel) this.mModel.buttonList.get(indexB)).key, true);
            if (!TextUtils.isEmpty(instruction)) {
                array.add(instruction);
            }
        }

        return array;
    }
}
