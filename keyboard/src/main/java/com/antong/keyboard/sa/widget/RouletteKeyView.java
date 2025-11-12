package com.antong.keyboard.sa.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.antong.keyboard.R;
import com.antong.keyboard.sa.KeyInfo;
import com.antong.keyboard.sa.callback.OnKeyEventListener;
import com.antong.keyboard.sa.callback.OnPositionChangeListener;
import com.antong.keyboard.sa.constants.ControllerStatus;
import com.antong.keyboard.sa.constants.GameConstants;
import com.antong.keyboard.sa.model.RoulettePart;

import java.util.ArrayList;
import java.util.List;

public class RouletteKeyView extends FrameLayout {

    private float radius = 0f;

    private RectF rouletteRectF = new RectF();
    private Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private boolean isDrag = false;

    private float lastX = 0f;
    private float lastY = 0f;

    private int parentWidth = 0;
    private int parentHeight = 0;

    private OnPositionChangeListener positionListener = null;

    private OnKeyEventListener onKeyEventListener = null;

    private List<RoulettePart> rouletteParts = null;

    private Drawable thumbDrawable = null;
    private float thumbSize = 0f;
    private Rect thumbRect = new Rect();
    private String thumbText = "";

    private boolean showRoulette = false;

    private int firstTouchId = 0;

    private int currentIndex = -1;

    public RouletteKeyView(@NonNull Context context) {
        this(context, null);
    }

    public RouletteKeyView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RouletteKeyView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    private void init() {
        arcPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        arcPaint.setDither(true);
        arcPaint.setStrokeWidth(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2f, getContext().getResources().getDisplayMetrics()));
        arcPaint.setColor(Color.parseColor("#4D000000"));

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setDither(true);
        textPaint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10f, getContext().getResources().getDisplayMetrics()));

        thumbDrawable = ContextCompat.getDrawable(getContext(), R.drawable.img_roulette_key);

        setClipToOutline(false);
        setClipToPadding(false);
        setClipChildren(false);

        setBackgroundColor(Color.TRANSPARENT);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(width, height);

        // 整体圆角
        radius = (size - getPaddingLeft() * 2) / 2f;

        // 整体矩形
        rouletteRectF.set(
                (float) getPaddingLeft(),
                (float) getPaddingLeft(),
                (float) (size - getPaddingLeft()),
                (float) (size - getPaddingLeft())
        );

        // thumb矩形
        thumbSize = width / 3f;
        thumbRect.set(
                (int) (rouletteRectF.left + thumbSize),
                (int) (rouletteRectF.top + thumbSize),
                (int) (rouletteRectF.right - thumbSize),
                (int) (rouletteRectF.bottom - thumbSize)
        );

        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (rouletteParts != null) {
            try {
                if (showRoulette) {
                    for (RoulettePart part : rouletteParts) {
                        // 绘制圆弧
                        arcPaint.setColor(part.isSelected() ? Color.parseColor("#73C6EC4B") : Color.parseColor("#4D000000"));
                        canvas.drawArc(rouletteRectF, part.getStartAngle(), part.getAngle(), true, arcPaint);

                        // 绘制圆弧文本
                        drawRouletteName(canvas, part);
                    }
                }

                // 绘制中心thumb
                if (thumbDrawable != null) {
                    Bitmap bitmap = drawable2Bitmap(thumbDrawable, (int) thumbSize, (int) thumbSize);
                    canvas.drawBitmap(bitmap, null, thumbRect, thumbPaint);
                }

                if (!TextUtils.isEmpty(thumbText)) {
                    drawCenterText(canvas, thumbText);
                }
            } catch (Exception e) {
                Log.e("draw fail", e.getMessage());
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int actionMasked = event.getActionMasked();
        switch (actionMasked) {
            case MotionEvent.ACTION_DOWN:
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    setPressed(true);
                    isDrag = false;
                    if (getParent() instanceof ViewGroup) {
                        parentWidth = ((ViewGroup) getParent()).getWidth();
                        parentHeight = ((ViewGroup) getParent()).getHeight();
                    }
                    lastX = event.getX();
                    lastY = event.getY();
                } else if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                    // 按压中部展示轮盘
                    boolean thumbTouch = isThumbTouch(event.getX(), event.getY());
                    if (thumbTouch) {
                        firstTouchId = event.getPointerId(event.getActionIndex());
//                        AppVibrateUtils.vibrate();
                        showRoulette = true;
                        invalidate();
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    isDrag = parentWidth > 0 && parentHeight > 0;
                    float offsetX = event.getX() - lastX;
                    float offsetY = event.getY() - lastY;
                    double distance = Math.sqrt((offsetX * offsetX + offsetY * offsetY));
                    if (distance < 0.6) {
                        isDrag = false;
                    } else {
                        float moveX = getX() + offsetX;
                        float moveY = getY() + offsetY;
                        float minX = (getWidth() * getScaleX() - getWidth()) / 2;
                        float minY = (getHeight() * getScaleY() - getHeight()) / 2;
                        float maxX = parentWidth - getWidth() - minX;
                        float maxY = parentHeight - getHeight() - minY;
                        moveX = moveX < minX ? minX : (moveX > maxX ? maxX : moveX);
                        moveY = moveY < minY ? minY : (moveY > maxY ? maxY : moveY);
                        setX(moveX);
                        setY(moveY);
                    }
                } else if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                    if (rouletteRectF.contains(event.getX(), event.getY())) {
                        if (rouletteParts != null) {
                            int position = computePosition(event.getX(), event.getY());
//            LogUtils.d("computePosition result:" + position);
                            if (position != currentIndex && position >= 0 && position < rouletteParts.size()) {
                                // 上一个按键抬起
                                if (currentIndex >= 0 && currentIndex < rouletteParts.size()) {
                                    onKeyEventListener.onButtonPress(rouletteParts.get(currentIndex).getKeyInfo(), false);
                                }
                                // 当前键按下
                                onKeyEventListener.onButtonPress(rouletteParts.get(position).getKeyInfo(), true);
                                for (int index = 0; index < rouletteParts.size(); index++) {
                                    rouletteParts.get(index).setSelected(index == position);
                                }
                                currentIndex = position;
                                invalidate();
                            }
                        }
                    }
                }
                break;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                    setPressed(false);
                    int[] location = new int[2];
                    getLocationOnScreen(location);
                    if (positionListener != null) {
                        positionListener.onPositionChange(location[0], location[1]);
                    }
                    if (!isDrag) {
                        performClick();
                    }
                } else if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                    showRoulette = false;
                    if (rouletteParts != null) {
                        List<RoulettePart> list = rouletteParts;
                        if (currentIndex >= 0 && currentIndex < list.size()) {
                            list.get(currentIndex).setSelected(false);
                            if (onKeyEventListener != null) {
                                onKeyEventListener.onButtonPress(list.get(currentIndex).getKeyInfo(), false);
                            }
                        }
                    }
                    currentIndex = -1;
                    invalidate();
                }
                break;
        }
        return event.getPointerId(event.getActionIndex()) == firstTouchId;
    }

    public void setShowRoulette(boolean maskEnable) {
        this.showRoulette = maskEnable;
    }

    private void drawRouletteName(Canvas canvas, RoulettePart roulettePart) {
        String name = roulettePart.getKeyInfo().getText() != null ? roulettePart.getKeyInfo().getText() : "";
        Path path = new Path();
        path.addArc(rouletteRectF, roulettePart.getStartAngle(), roulettePart.getAngle());

        float midAngle = roulettePart.getStartAngle() + roulettePart.getAngle() / 2;
        float x = rouletteRectF.centerX() + radius * (float) Math.cos(Math.toRadians(midAngle)) * 0.75f;
        float y = rouletteRectF.centerY() + radius * (float) Math.sin(Math.toRadians(midAngle)) * 0.75f;

        textPaint.setColor(Color.WHITE);
        Paint.FontMetrics fontMetrics = textPaint.getFontMetrics();
        float distance = (fontMetrics.bottom - fontMetrics.top) / 2 - fontMetrics.bottom;
        float baseline = y + distance;

        canvas.drawText(name, x, baseline, textPaint);
    }

    private void drawCenterText(Canvas canvas, String text) {
        textPaint.setColor(Color.parseColor("#99FFFFFF"));
        Paint.FontMetrics fontMetrics = textPaint.getFontMetrics();
        float distance = (fontMetrics.bottom - fontMetrics.top) / 2 - fontMetrics.bottom;
        float baseline = rouletteRectF.centerY() + distance;
        canvas.drawText(text, rouletteRectF.centerX(), baseline, textPaint);
    }

    private Boolean isThumbTouch(float x, float y) {
        return thumbRect.contains((int) x, (int) y);
    }

    private int computePosition(float x, float y) {
        for (int index = 0; index < rouletteParts.size(); index++) {
            RoulettePart part = rouletteParts.get(index);
            if (isPointInSector(x, y, rouletteRectF.centerX(), rouletteRectF.centerY(), radius, part.getStartAngle(), part.getAngle())) {
                return index;
            }
        }
        return -1;
    }

    private boolean isPointInSector(
            float pointX,
            float pointY,
            float centerX,
            float centerY,
            float radius,
            float startAngle,
            float sweepAngle
    ) {
        // 计算点相对于扇形中心的角度
        double angle = Math.atan2(pointY - centerY, pointX - centerX);
        if (angle < 0) {
            angle += 2 * Math.PI;
        }
        // 转换角度至 0-360 度
        double angleDegrees = angle * (180.0 / Math.PI);

        // 将角度限制在 0-360 度范围内
        if (angleDegrees < 0) {
            angleDegrees += 360.0;
        }

        // 判断点是否在扇形起始角度之后
        if (angleDegrees < startAngle) {
            angleDegrees += 360.0;
        }

        // 计算扇形起始角度和终止角度
        double endAngle = startAngle + sweepAngle;

        // 检查点是否在扇形的范围内
        return angleDegrees >= startAngle && angleDegrees < endAngle &&
                Math.hypot(pointX - centerX, pointY - centerY) <= radius;
    }

    private Bitmap drawable2Bitmap(Drawable drawable, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        return bitmap;
    }

    public void setKeyInfo(KeyInfo keyInfo) {
        List<KeyInfo> composeArr = keyInfo.getComposeArr();
        if (composeArr == null || composeArr.isEmpty()) {
            return;
        }

        thumbText = keyInfo.getText();
        rouletteParts = new ArrayList<>();
        int startAngel = 0;
        // 360度-轮盘区域数量 * 间隔宽度
        int totalAngel = 360;

        for (KeyInfo info : composeArr) {
            int angle = totalAngel / composeArr.size();
            RoulettePart element = new RoulettePart(info, startAngel, angle);
            rouletteParts.add(element);
            startAngel += angle;
        }
        showRoulette = GameConstants.controllerStatus != ControllerStatus.Normal;
        invalidate();
    }

    public void setOnKeyEventListener(OnKeyEventListener onKeyEventListener) {
        this.onKeyEventListener = onKeyEventListener;
    }

    public void setPositionListener(OnPositionChangeListener positionListener) {
        this.positionListener = positionListener;
    }
}
