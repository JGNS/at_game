package com.antong.keyboard.sa.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.VectorDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.antong.keyboard.R;
import com.antong.keyboard.sa.KeyInfo;
import com.antong.keyboard.sa.callback.OnAngleChangeListener;
import com.antong.keyboard.sa.callback.OnPositionChangeListener;
import com.antong.keyboard.sa.callback.OnPositionOffsetListener;
import com.antong.keyboard.sa.callback.OnShakeListener;
import com.antong.keyboard.sa.constants.ControllerStatus;
import com.antong.keyboard.sa.constants.GameConstants;
import com.antong.keyboard.sa.model.CallBackMode;
import com.antong.keyboard.sa.model.Direction;
import com.antong.keyboard.sa.model.DirectionMode;
import com.antong.keyboard.sa.utils.ImageLoader;
import com.antong.keyboard.sa.utils.SizeUtils;

public class RockerViewAt extends View {

    private static final int DEFAULT_SIZE = 400;
    private static final int DEFAULT_ROCKER_RADIUS = DEFAULT_SIZE / 8;

    // 角度
    private static final double ANGLE_0 = 0.0;
    private static final double ANGLE_360 = 360.0;

    // 360°水平方向平分2份的边缘角度
    private static final double ANGLE_HORIZONTAL_2D_OF_0P = 90.0;
    private static final double ANGLE_HORIZONTAL_2D_OF_1P = 270.0;

    // 360°垂直方向平分2份的边缘角度
    private static final double ANGLE_VERTICAL_2D_OF_0P = 0.0;
    private static final double ANGLE_VERTICAL_2D_OF_1P = 180.0;

    // 360°平分4份的边缘角度
    private static final double ANGLE_4D_OF_0P = 0.0;
    private static final double ANGLE_4D_OF_1P = 90.0;
    private static final double ANGLE_4D_OF_2P = 180.0;
    private static final double ANGLE_4D_OF_3P = 270.0;

    // 360°平分4份的边缘角度(旋转45度)
    private static final double ANGLE_ROTATE45_4D_OF_0P = 45.0;
    private static final double ANGLE_ROTATE45_4D_OF_1P = 135.0;
    private static final double ANGLE_ROTATE45_4D_OF_2P = 225.0;
    private static final double ANGLE_ROTATE45_4D_OF_3P = 315.0;

    // 360°平分8份的边缘角度
    private static final double ANGLE_8D_OF_0P = 22.5;
    private static final double ANGLE_8D_OF_1P = 67.5;
    private static final double ANGLE_8D_OF_2P = 112.5;
    private static final double ANGLE_8D_OF_3P = 157.5;
    private static final double ANGLE_8D_OF_4P = 202.5;
    private static final double ANGLE_8D_OF_5P = 247.5;
    private static final double ANGLE_8D_OF_6P = 292.5;
    private static final double ANGLE_8D_OF_7P = 337.5;

    // 可移动区域资源类型
    private static final int BACKGROUND_MODE_PIC = 0;
    private static final int BACKGROUND_MODE_COLOR = 1;
    private static final int BACKGROUND_MODE_XML = 2;
    private static final int BACKGROUND_MODE_NULL = 3;

    // 摇杆资源类型
    private static final int ROCKER_MODE_PIC = 4;
    private static final int ROCKER_MODE_COLOR = 5;
    private static final int ROCKER_MODE_XML = 6;
    private static final int ROCKER_MODE_NULL = 7;

    // 箭头资源类型
    private static final int ARROW_MODE_PIC = 8;
    private static final int ARROW_MODE_XML = 9;
    private static final int ARROW_MODE_NULL = 10;


    // 画笔
    private Paint backgroundPaint;
    private Paint rockerPaint;
    private Paint arrowPaint;

    // 中心点
    private Point centerPoint;
    private Point rockerCenterPosition;

    // 半径
    private int backgroundRadius = 0;
    private int rockerRadius = 0;
    private int arrowRadius = 0;

    // 回调
    private CallBackMode callBackMode = CallBackMode.CALL_BACK_MODE_MOVE;
    private OnAngleChangeListener angleChangeListener;
    private OnShakeListener shakeListener;

    // 方向
    private DirectionMode directionMode;
    private Direction tempDirection = Direction.DIRECTION_CENTER;

    // 图形
    private int backgroundDrawableMode = BACKGROUND_MODE_NULL;
    private Bitmap backgroundBitmap;
    private int backgroundColor = 0;
    private Rect backgroundSrcRect = new Rect();
    private Rect backgroundDstRect = new Rect();
    private int rockerDrawableMode = ROCKER_MODE_NULL;
    private Bitmap rockerBitmap;
    private int rockerColor = 0;
    private Rect rockerSrcRect = new Rect();
    private Rect rockerDstRect = new Rect();
    private int arrowDrawableMode = ARROW_MODE_NULL;
    private Bitmap arrowBitmap;
    private Rect arrowSrcRect = new Rect();
    private Rect arrowDstRect = new Rect();

    private boolean showArrow = false;

    private float arrowAngle = 270.0f;

    private boolean isDrag = false;

    private float lastX = 0f;
    private float lastY = 0f;

    private int parentWidth = 0;
    private int parentHeight = 0;

    private OnPositionChangeListener positionChangeListener;
    private OnPositionOffsetListener positionOffsetListener;

    private int firstTouchId = 0;

    private KeyInfo currentKeyInfo;
    private boolean loadingFromUrl = false;
    
    // 存储最大背景的激活状态图片
    private Bitmap backgroundBitmapActive;  // stickBackgroundImageActive（最大背景激活状态）
    private Bitmap zoneBackgroundBitmap;    // zoneBackgroundImage（中间可拖拽的球）
    private boolean isRockerActive = false;  // 摇杆是否处于激活状态

    public RockerViewAt(Context context) {
        this(context, null);
    }

    public RockerViewAt(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);

    }

    public RockerViewAt(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, @Nullable AttributeSet attrs) {
        initAttribute(context, attrs);

        // 移动背景画笔
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setDither(true);

        //摇杆画笔
        rockerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rockerPaint.setDither(true);

        // 箭头画笔
        arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arrowPaint.setDither(true);

        // 中心点
        centerPoint = new Point();
        rockerCenterPosition = new Point();
    }

    private void initAttribute(Context context, AttributeSet attrs) {
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.RockerView);
        Drawable drawable = typedArray.getDrawable(R.styleable.RockerView_rockerBackground);
        if (drawable instanceof BitmapDrawable) {
            backgroundBitmap = ((BitmapDrawable) drawable).getBitmap();
            backgroundDrawableMode = BACKGROUND_MODE_PIC;
        } else if (drawable instanceof GradientDrawable || drawable instanceof VectorDrawable) {
            backgroundBitmap = drawable2Bitmap(drawable);
            backgroundDrawableMode = BACKGROUND_MODE_XML;
        } else if (drawable instanceof ColorDrawable) {
            backgroundColor = ((ColorDrawable) drawable).getColor();
            backgroundDrawableMode = BACKGROUND_MODE_COLOR;
        }

        Drawable rocker = typedArray.getDrawable(R.styleable.RockerView_rockerScr);
        if (rocker != null) {
            if (rocker instanceof BitmapDrawable) {
                rockerBitmap = ((BitmapDrawable) rocker).getBitmap();
                rockerDrawableMode = ROCKER_MODE_PIC;
            } else if (drawable instanceof GradientDrawable || drawable instanceof VectorDrawable) {
                rockerBitmap = drawable2Bitmap(rocker);
                rockerDrawableMode = ROCKER_MODE_XML;
            } else if (drawable instanceof ColorDrawable) {
                rockerColor = ((ColorDrawable) rocker).getColor();
                rockerDrawableMode = ROCKER_MODE_COLOR;
            }
        }

        Drawable arrow = typedArray.getDrawable(R.styleable.RockerView_rockerArrow);
        if (arrow != null) {
            if (arrow instanceof BitmapDrawable) {
                arrowBitmap = ((BitmapDrawable) arrow).getBitmap();
                arrowDrawableMode = ROCKER_MODE_PIC;
            } else if (arrow instanceof GradientDrawable || arrow instanceof VectorDrawable) {
                arrowBitmap = drawable2Bitmap(arrow);
                arrowDrawableMode = ARROW_MODE_XML;
            }
        }

        rockerRadius = typedArray.getDimensionPixelOffset(R.styleable.RockerView_rockerRadius, DEFAULT_ROCKER_RADIUS);
        typedArray.recycle();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);
        int measureWidth;
        int measureHeight;
        if (widthMode == MeasureSpec.EXACTLY) {
            measureWidth = widthSize;
        } else {
            measureWidth = DEFAULT_SIZE;
        }

        if (heightMode == MeasureSpec.EXACTLY) {
            measureHeight = heightSize;
        } else {
            measureHeight = DEFAULT_SIZE;
        }

        setMeasuredDimension(measureWidth, measureHeight);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int cx = getMeasuredWidth() / 2;
        int cy = getMeasuredHeight() / 2;

        // 中心点
        centerPoint.set(cx, cy);

        if (getMeasuredWidth() <= getMeasuredHeight()) {
            arrowRadius = cx;
        } else {
            arrowRadius = cy;
        }
        backgroundRadius = arrowRadius - SizeUtils.dp2px(8f);

        // 中心位置
        if (0 == rockerCenterPosition.x || 0 == rockerCenterPosition.y) {
            rockerCenterPosition.set(centerPoint.x, centerPoint.y);
        }

        // 1. 画最大背景（stickBackgroundImage / stickBackgroundImageActive）
        // 根据激活状态选择最大背景图片
        Bitmap currentBackgroundBitmap;
        if (isRockerActive && backgroundBitmapActive != null) {
            // 激活状态：使用 stickBackgroundImageActive
            currentBackgroundBitmap = backgroundBitmapActive;
        } else if (backgroundBitmap != null) {
            // 正常状态：使用 stickBackgroundImage
            currentBackgroundBitmap = backgroundBitmap;
        } else {
            currentBackgroundBitmap = null;
        }
        
        if (currentBackgroundBitmap != null) {
            // 最大背景铺满整个 View
            backgroundSrcRect.set(0, 0, currentBackgroundBitmap.getWidth(), currentBackgroundBitmap.getHeight());
            backgroundDstRect.set(0, 0, getMeasuredWidth(), getMeasuredHeight());
            canvas.drawBitmap(currentBackgroundBitmap, backgroundSrcRect, backgroundDstRect, backgroundPaint);
        }

        // 2. 画中间可拖拽的球（zoneBackgroundImage）- 跟随手指移动，大小为80%
        if (zoneBackgroundBitmap != null) {
            // 计算球的半径，并缩小到80%
            rockerRadius = (int) (arrowRadius / 2.5 * 0.8f);
            Rect zoneSrcRect = new Rect(0, 0, zoneBackgroundBitmap.getWidth(), zoneBackgroundBitmap.getHeight());
            Rect zoneDstRect = new Rect(
                    rockerCenterPosition.x - rockerRadius,
                    rockerCenterPosition.y - rockerRadius,
                    rockerCenterPosition.x + rockerRadius,
                    rockerCenterPosition.y + rockerRadius
            );
            canvas.drawBitmap(zoneBackgroundBitmap, zoneSrcRect, zoneDstRect, rockerPaint);
        }

        // 画箭头
        if (ARROW_MODE_PIC == arrowDrawableMode || ARROW_MODE_XML == arrowDrawableMode) {
            if (showArrow) {
                if (arrowBitmap != null) {
                    arrowSrcRect.set(0, 0, arrowBitmap.getWidth(), arrowBitmap.getHeight());
                    arrowDstRect.set(
                            centerPoint.x - arrowRadius,
                            centerPoint.y - arrowRadius,
                            centerPoint.x + arrowRadius,
                            centerPoint.y + arrowRadius
                    );
                    canvas.rotate(arrowAngle + 90f, centerPoint.x, centerPoint.y);
                    canvas.drawBitmap(arrowBitmap, arrowSrcRect, arrowDstRect, arrowPaint);
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event != null) {
            int actionMasked = event.getActionMasked();
            switch (actionMasked) {
                case MotionEvent.ACTION_DOWN:
                    setPressed(true);
                    if (GameConstants.controllerStatus == ControllerStatus.Normal) {
//                        LogUtils.d("onTouchEventDOWN:${it.getPointerId(it.actionIndex)}, $firstTouchId")
                        firstTouchId = event.getPointerId(event.getActionIndex());
                        isRockerActive = true;  // 激活摇杆
                        callBackStart();
                        getRockerPositionPoint(new Point((int) event.getX(), (int) event.getY()));
                    }
                    break;
                case MotionEvent.ACTION_MOVE: {
                    if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                        isDrag = parentWidth > 0 && parentHeight > 0;
                        float offsetX = event.getX() - lastX;
                        float offsetY = event.getY() - lastY;
                        double distance = Math.sqrt(offsetX * offsetX + offsetY * offsetY);
                        if (distance < 0.6) {
                            isDrag = false;
                        } else {
                            float moveX = getX() + offsetX;
                            float moveY = getY() + offsetY;
                            float minX = (getWidth() * getScaleX() - getWidth()) / 2;
                            float minY = (getHeight() * getScaleY() - getHeight()) / 2;
                            float maxX = parentWidth - getWidth() - minX;
                            float maxY = parentHeight - getHeight() - minY;
                            moveX = Math.max(minX, Math.min(moveX, maxX));
                            moveY = Math.max(minY, Math.min(moveY, maxY));
                            setX(moveX);
                            setY(moveY);
                        }
                    } else if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                        if (event.getPointerId(event.getActionIndex()) == firstTouchId) {
                            getRockerPositionPoint(new Point((int) event.getX(), (int) event.getY()));
                        }
                    }
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    setPressed(false);
                    // 回调 结束
                    if (GameConstants.controllerStatus == ControllerStatus.Edit) {
                        int[] location = new int[2];
                        getLocationOnScreen(location);
                        if (positionChangeListener != null) {
                            positionChangeListener.onPositionChange(location[0], location[1]);
                        }
                        if (!isDrag) {
                            performClick();
                        }
                    } else if (GameConstants.controllerStatus == ControllerStatus.Normal) {
                        // LogUtils.d("onTouchEventUP:" + event.getPointerId(event.getActionIndex()) + ", " + firstTouchId);
                        if (event.getPointerId(event.getActionIndex()) == firstTouchId) {
                            isRockerActive = false;  // 取消激活状态
                            callBackFinish();
                            moveRocker(centerPoint);
                            showArrow = false;
                            invalidate();
                        }
                    }
                    break;
                case MotionEvent.ACTION_POINTER_UP:
                    // LogUtils.d("onTouchEventPOINTERUP:" + event.getPointerId(event.getActionIndex()) + ", " + firstTouchId);
                    if (event.getPointerId(event.getActionIndex()) == firstTouchId) {
                        isRockerActive = false;  // 取消激活状态
                        callBackFinish();
                        moveRocker(centerPoint);
                        showArrow = false;
                        invalidate();
                    }
                    break;
            }
            return event.getPointerId(event.getActionIndex()) == firstTouchId;
        }
        return super.onTouchEvent(event);
    }

    private void callBackFinish() {
        tempDirection = Direction.DIRECTION_CENTER;
        if (angleChangeListener != null) {
            angleChangeListener.onFinish();
        }

        if (shakeListener != null) {
            shakeListener.onFinish();
        }

        if (positionOffsetListener != null) {
            positionOffsetListener.onPosition(0.0f, 0.0f);
        }
    }

    private void getRockerPositionPoint(Point touchPoint) {
        // 两点在X轴的距离
        float lenX = (touchPoint.x - centerPoint.x);
        // 两点在Y轴距离
        float lenY = (touchPoint.y - centerPoint.y);
        // 两点距离
        double lenXY = Math.sqrt((lenX * lenX + lenY * lenY));
        // 计算弧度

        double radian;

        if (touchPoint.y < centerPoint.y) {
            radian = Math.acos((lenX / lenXY)) * -1;
        } else {
            radian = Math.acos((lenX / lenXY)) * 1;
        }

        Point point;
        if (lenXY + rockerRadius <= backgroundRadius) {
            point = touchPoint;
        } else {
            // 计算要显示的位置
            double showPointX = (centerPoint.x + (backgroundRadius - rockerRadius) * Math.cos(radian));
            double showPointY = (centerPoint.y + (backgroundRadius - rockerRadius) * Math.sin(radian));
            point = new Point((int) showPointX, (int) showPointY);
        }

        moveRocker(point);
        showArrow = true;
        invalidate();

        int distance = backgroundRadius - rockerRadius;
        float offsetX = (point.x - centerPoint.x);
        float offsetY = (centerPoint.y - point.y);
        if (positionOffsetListener != null) {
            positionOffsetListener.onPosition(offsetX / distance, offsetY / distance);
        }
        // 计算角度
        arrowAngle = radian2Angle(radian);
        // 回调 返回参数
        callBack();
    }

    private void callBack() {
        if (angleChangeListener != null) {
            angleChangeListener.angle(arrowAngle);
        }

        if (shakeListener != null) {
            if (CallBackMode.CALL_BACK_MODE_MOVE == callBackMode) {
                switch (directionMode) {
                    case DIRECTION_2_HORIZONTAL:
                        if ((ANGLE_0 <= arrowAngle && ANGLE_HORIZONTAL_2D_OF_0P > arrowAngle) ||
                                (ANGLE_HORIZONTAL_2D_OF_1P <= arrowAngle && ANGLE_360 > arrowAngle)) {
                            // 右
                            shakeListener.direction(Direction.DIRECTION_RIGHT);
                        } else if (ANGLE_HORIZONTAL_2D_OF_0P <= arrowAngle && ANGLE_HORIZONTAL_2D_OF_1P > arrowAngle) {
                            // 左
                            shakeListener.direction(Direction.DIRECTION_LEFT);
                        }
                        break;

                    case DIRECTION_2_VERTICAL:
                        if (ANGLE_VERTICAL_2D_OF_0P <= arrowAngle && ANGLE_VERTICAL_2D_OF_1P > arrowAngle) {
                            // 下
                            shakeListener.direction(Direction.DIRECTION_DOWN);
                        } else if (ANGLE_VERTICAL_2D_OF_1P <= arrowAngle && ANGLE_360 > arrowAngle) {
                            // 上
                            shakeListener.direction(Direction.DIRECTION_UP);
                        }
                        break;

                    case DIRECTION_4_ROTATE_0:
                        if (ANGLE_4D_OF_0P <= arrowAngle && ANGLE_4D_OF_1P > arrowAngle) {
                            // 右下
                            shakeListener.direction(Direction.DIRECTION_DOWN_RIGHT);
                        } else if (ANGLE_4D_OF_1P <= arrowAngle && ANGLE_4D_OF_2P > arrowAngle) {
                            // 左下
                            shakeListener.direction(Direction.DIRECTION_DOWN_LEFT);
                        } else if (ANGLE_4D_OF_2P <= arrowAngle && ANGLE_4D_OF_3P > arrowAngle) {
                            // 左上
                            shakeListener.direction(Direction.DIRECTION_UP_LEFT);
                        } else if (ANGLE_4D_OF_3P <= arrowAngle && ANGLE_360 > arrowAngle) {
                            // 右上
                            shakeListener.direction(Direction.DIRECTION_UP_RIGHT);
                        }
                        break;

                    case DIRECTION_4_ROTATE_45:
                        if ((ANGLE_0 <= arrowAngle && ANGLE_ROTATE45_4D_OF_0P > arrowAngle) ||
                                (ANGLE_ROTATE45_4D_OF_3P <= arrowAngle && ANGLE_360 > arrowAngle)) {
                            // 右
                            shakeListener.direction(Direction.DIRECTION_RIGHT);
                        } else if (ANGLE_ROTATE45_4D_OF_0P <= arrowAngle && ANGLE_ROTATE45_4D_OF_1P > arrowAngle) {
                            // 下
                            shakeListener.direction(Direction.DIRECTION_DOWN);
                        } else if (ANGLE_ROTATE45_4D_OF_1P <= arrowAngle && ANGLE_ROTATE45_4D_OF_2P > arrowAngle) {
                            // 左
                            shakeListener.direction(Direction.DIRECTION_LEFT);
                        } else if (ANGLE_ROTATE45_4D_OF_2P <= arrowAngle && ANGLE_ROTATE45_4D_OF_3P > arrowAngle) {
                            // 上
                            shakeListener.direction(Direction.DIRECTION_UP);
                        }
                        break;

                    case DIRECTION_8:
                        if ((ANGLE_0 <= arrowAngle && ANGLE_8D_OF_0P > arrowAngle) ||
                                (ANGLE_8D_OF_7P <= arrowAngle && ANGLE_360 > arrowAngle)) {
                            // 右
                            shakeListener.direction(Direction.DIRECTION_RIGHT);
                        } else if (ANGLE_8D_OF_0P <= arrowAngle && ANGLE_8D_OF_1P > arrowAngle) {
                            // 右下
                            shakeListener.direction(Direction.DIRECTION_DOWN_RIGHT);
                        } else if (ANGLE_8D_OF_1P <= arrowAngle && ANGLE_8D_OF_2P > arrowAngle) {
                            // 下
                            shakeListener.direction(Direction.DIRECTION_DOWN);
                        } else if (ANGLE_8D_OF_2P <= arrowAngle && ANGLE_8D_OF_3P > arrowAngle) {
                            // 左下
                            shakeListener.direction(Direction.DIRECTION_DOWN_LEFT);
                        } else if (ANGLE_8D_OF_3P <= arrowAngle && ANGLE_8D_OF_4P > arrowAngle) {
                            // 左
                            shakeListener.direction(Direction.DIRECTION_LEFT);
                        } else if (ANGLE_8D_OF_4P <= arrowAngle && ANGLE_8D_OF_5P > arrowAngle) {
                            // 左上
                            shakeListener.direction(Direction.DIRECTION_UP_LEFT);
                        } else if (ANGLE_8D_OF_5P <= arrowAngle && ANGLE_8D_OF_6P > arrowAngle) {
                            // 上
                            shakeListener.direction(Direction.DIRECTION_UP);
                        } else if (ANGLE_8D_OF_6P <= arrowAngle && ANGLE_8D_OF_7P > arrowAngle) {
                            // 右上
                            shakeListener.direction(Direction.DIRECTION_UP_RIGHT);
                        }
                        break;

                    default:
                        break;
                }
            } else if (callBackMode == CallBackMode.CALL_BACK_MODE_STATE_CHANGE) {
                switch (directionMode) {
                    case DIRECTION_2_HORIZONTAL:
                        if (((ANGLE_0 <= arrowAngle && ANGLE_HORIZONTAL_2D_OF_0P > arrowAngle) ||
                                (ANGLE_HORIZONTAL_2D_OF_1P <= arrowAngle && ANGLE_360 > arrowAngle)) && tempDirection != Direction.DIRECTION_RIGHT) {
                            // 右
                            tempDirection = Direction.DIRECTION_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_RIGHT);
                        } else if (ANGLE_HORIZONTAL_2D_OF_0P <= arrowAngle && ANGLE_HORIZONTAL_2D_OF_1P > arrowAngle && tempDirection != Direction.DIRECTION_LEFT) {
                            // 左
                            tempDirection = Direction.DIRECTION_LEFT;
                            shakeListener.direction(Direction.DIRECTION_LEFT);
                        }
                        break;

                    case DIRECTION_2_VERTICAL:
                        if (ANGLE_VERTICAL_2D_OF_0P <= arrowAngle && ANGLE_VERTICAL_2D_OF_1P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN) {
                            // 下
                            tempDirection = Direction.DIRECTION_DOWN;
                            shakeListener.direction(Direction.DIRECTION_DOWN);
                        } else if (ANGLE_VERTICAL_2D_OF_1P <= arrowAngle && ANGLE_360 > arrowAngle && tempDirection != Direction.DIRECTION_UP) {
                            // 上
                            tempDirection = Direction.DIRECTION_UP;
                            shakeListener.direction(Direction.DIRECTION_UP);
                        }
                        break;

                    case DIRECTION_4_ROTATE_0:
                        if (ANGLE_4D_OF_0P <= arrowAngle && ANGLE_4D_OF_1P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN_RIGHT) {
                            // 右下
                            tempDirection = Direction.DIRECTION_DOWN_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_DOWN_RIGHT);
                        } else if (ANGLE_4D_OF_1P <= arrowAngle && ANGLE_4D_OF_2P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN_LEFT) {
                            // 左下
                            tempDirection = Direction.DIRECTION_DOWN_LEFT;
                            shakeListener.direction(Direction.DIRECTION_DOWN_LEFT);
                        } else if (ANGLE_4D_OF_2P <= arrowAngle && ANGLE_4D_OF_3P > arrowAngle && tempDirection != Direction.DIRECTION_UP_LEFT) {
                            // 左上
                            tempDirection = Direction.DIRECTION_UP_LEFT;
                            shakeListener.direction(Direction.DIRECTION_UP_LEFT);
                        } else if (ANGLE_4D_OF_3P <= arrowAngle && ANGLE_360 > arrowAngle && tempDirection != Direction.DIRECTION_UP_RIGHT) {
                            // 右上
                            tempDirection = Direction.DIRECTION_UP_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_UP_RIGHT);
                        }
                        break;

                    case DIRECTION_4_ROTATE_45:
                        if (((ANGLE_0 <= arrowAngle && ANGLE_ROTATE45_4D_OF_0P > arrowAngle) ||
                                (ANGLE_ROTATE45_4D_OF_3P <= arrowAngle && ANGLE_360 > arrowAngle)) && tempDirection != Direction.DIRECTION_RIGHT) {
                            // 右
                            tempDirection = Direction.DIRECTION_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_RIGHT);
                        } else if (ANGLE_ROTATE45_4D_OF_0P <= arrowAngle && ANGLE_ROTATE45_4D_OF_1P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN) {
                            // 下
                            tempDirection = Direction.DIRECTION_DOWN;
                            shakeListener.direction(Direction.DIRECTION_DOWN);
                        } else if (ANGLE_ROTATE45_4D_OF_1P <= arrowAngle && ANGLE_ROTATE45_4D_OF_2P > arrowAngle && tempDirection != Direction.DIRECTION_LEFT) {
                            // 左
                            tempDirection = Direction.DIRECTION_LEFT;
                            shakeListener.direction(Direction.DIRECTION_LEFT);
                        } else if (ANGLE_ROTATE45_4D_OF_2P <= arrowAngle && ANGLE_ROTATE45_4D_OF_3P > arrowAngle && tempDirection != Direction.DIRECTION_UP) {
                            // 上
                            tempDirection = Direction.DIRECTION_UP;
                            shakeListener.direction(Direction.DIRECTION_UP);
                        }
                        break;
                    case DIRECTION_8:
                        if (((ANGLE_0 <= arrowAngle && ANGLE_8D_OF_0P > arrowAngle) ||
                                (ANGLE_8D_OF_7P <= arrowAngle && ANGLE_360 > arrowAngle)) && tempDirection != Direction.DIRECTION_RIGHT) {
                            // 右
                            tempDirection = Direction.DIRECTION_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_RIGHT);
                        } else if (ANGLE_8D_OF_0P <= arrowAngle && ANGLE_8D_OF_1P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN_RIGHT) {
                            // 右下
                            tempDirection = Direction.DIRECTION_DOWN_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_DOWN_RIGHT);
                        } else if (ANGLE_8D_OF_1P <= arrowAngle && ANGLE_8D_OF_2P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN) {
                            // 下
                            tempDirection = Direction.DIRECTION_DOWN;
                            shakeListener.direction(Direction.DIRECTION_DOWN);
                        } else if (ANGLE_8D_OF_2P <= arrowAngle && ANGLE_8D_OF_3P > arrowAngle && tempDirection != Direction.DIRECTION_DOWN_LEFT) {
                            // 左下
                            tempDirection = Direction.DIRECTION_DOWN_LEFT;
                            shakeListener.direction(Direction.DIRECTION_DOWN_LEFT);
                        } else if (ANGLE_8D_OF_3P <= arrowAngle && ANGLE_8D_OF_4P > arrowAngle && tempDirection != Direction.DIRECTION_LEFT) {
                            // 左
                            tempDirection = Direction.DIRECTION_LEFT;
                            shakeListener.direction(Direction.DIRECTION_LEFT);
                        } else if (ANGLE_8D_OF_4P <= arrowAngle && ANGLE_8D_OF_5P > arrowAngle && tempDirection != Direction.DIRECTION_UP_LEFT) {
                            // 左上
                            tempDirection = Direction.DIRECTION_UP_LEFT;
                            shakeListener.direction(Direction.DIRECTION_UP_LEFT);
                        } else if (ANGLE_8D_OF_5P <= arrowAngle && ANGLE_8D_OF_6P > arrowAngle && tempDirection != Direction.DIRECTION_UP) {
                            // 上
                            tempDirection = Direction.DIRECTION_UP;
                            shakeListener.direction(Direction.DIRECTION_UP);
                        } else if (ANGLE_8D_OF_6P <= arrowAngle && ANGLE_8D_OF_7P > arrowAngle && tempDirection != Direction.DIRECTION_UP_RIGHT) {
                            // 右上
                            tempDirection = Direction.DIRECTION_UP_RIGHT;
                            shakeListener.direction(Direction.DIRECTION_UP_RIGHT);
                        }
                        break;
                }
            }
        }
    }

    private float radian2Angle(double radian) {
        float result = (float) (radian / Math.PI * 180);
        if (result >= 0) {
            return result;
        } else {
            return 360 + result;
        }
    }

    private void moveRocker(Point point) {
        rockerCenterPosition.set(point.x, point.y);
    }

    private void callBackStart() {
        tempDirection = Direction.DIRECTION_CENTER;
        if (angleChangeListener != null) {
            angleChangeListener.onStart();
        }
        if (shakeListener != null) {
            shakeListener.onStart();
        }
    }

    public void setBackgroundBitmap(Drawable drawable) {
        this.backgroundBitmap = drawable2Bitmap(drawable);
        this.backgroundDrawableMode = BACKGROUND_MODE_XML;
    }

    public void setRockerBitmap(Drawable drawable) {
        this.rockerBitmap = drawable2Bitmap(drawable);
        this.rockerDrawableMode = ROCKER_MODE_XML;
    }

    public void setArrowBitmap(Drawable drawable) {
        this.arrowBitmap = drawable2Bitmap(drawable);
        this.arrowDrawableMode = ARROW_MODE_XML;
    }

    /**
     * 从KeyInfo加载图片（支持网络图片）
     */
    public void setKeyInfo(KeyInfo keyInfo) {
        this.currentKeyInfo = keyInfo;

        // 检查是否有网络图片URL
        if (!TextUtils.isEmpty(keyInfo.getZoneBackgroundImage())) {
            loadingFromUrl = true;
            loadRockerImagesFromUrl(keyInfo);
        } else if (!TextUtils.isEmpty(keyInfo.getStickBackgroundImage())) {
            loadingFromUrl = true;
            loadRockerImagesFromUrl(keyInfo);
        }
    }

    /**
     * 从网络URL加载摇杆图片
     */
    private void loadRockerImagesFromUrl(KeyInfo keyInfo) {
        // 加载最大背景 - 正常状态（stickBackgroundImage）
        if (!TextUtils.isEmpty(keyInfo.getStickBackgroundImage())) {
            ImageLoader.getInstance().loadImage(keyInfo.getStickBackgroundImage(), new ImageLoader.ImageLoadCallback() {
                @Override
                public void onLoadSuccess(Bitmap bitmap) {
                    backgroundBitmap = bitmap;  // 最大背景正常状态
                    backgroundDrawableMode = BACKGROUND_MODE_PIC;
                    invalidate();
                }

                @Override
                public void onLoadFailed(String error) {
                    // 加载失败，保持默认
                }
            });
        }

        // 加载最大背景 - 激活状态（stickBackgroundImageActive）
        if (!TextUtils.isEmpty(keyInfo.getStickBackgroundImageActive())) {
            ImageLoader.getInstance().loadImage(keyInfo.getStickBackgroundImageActive(), new ImageLoader.ImageLoadCallback() {
                @Override
                public void onLoadSuccess(Bitmap bitmap) {
                    backgroundBitmapActive = bitmap;  // 最大背景激活状态
                    invalidate();
                }

                @Override
                public void onLoadFailed(String error) {
                    // 加载失败，使用正常状态图片
                    backgroundBitmapActive = null;
                }
            });
        }

        // 加载中间可拖拽的球（zoneBackgroundImage）- 跟随手指移动
        if (!TextUtils.isEmpty(keyInfo.getZoneBackgroundImage())) {
            ImageLoader.getInstance().loadImage(keyInfo.getZoneBackgroundImage(), new ImageLoader.ImageLoadCallback() {
                @Override
                public void onLoadSuccess(Bitmap bitmap) {
                    zoneBackgroundBitmap = bitmap;  // 中间可拖拽的球
                    invalidate();
                }

                @Override
                public void onLoadFailed(String error) {
                    // 加载失败，保持默认
                }
            });
        }
    }

    /**
     * Drawable 转 Bitmap
     *
     * @param drawable Drawable
     * @return Bitmap
     */
    private Bitmap drawable2Bitmap(Drawable drawable) {
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        return bitmap;
    }


    /**
     * 设置回调模式
     *
     * @param mode 回调模式
     */
    void setCallBackMode(CallBackMode mode) {
        callBackMode = mode;
    }

    /**
     * 添加摇杆摇动角度的监听
     *
     * @param listener 回调接口
     */
    void setOnAngleChangeListener(OnAngleChangeListener listener) {
        angleChangeListener = listener;
    }

    /**
     * 添加摇动的监听
     *
     * @param directionMode 监听的方向
     * @param listener      回调
     */
    public void setOnShakeListener(DirectionMode directionMode, OnShakeListener listener) {
        this.directionMode = directionMode;
        this.shakeListener = listener;
    }

    public void setOnPositionListener(OnPositionOffsetListener listener) {
        this.positionOffsetListener = listener;
    }

    public void setPositionChangeListener(OnPositionChangeListener positionChangeListener) {
        this.positionChangeListener = positionChangeListener;
    }
}
