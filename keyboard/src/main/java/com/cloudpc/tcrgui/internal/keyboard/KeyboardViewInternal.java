package com.cloudpc.tcrgui.internal.keyboard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.gamexigua.watermelon.keyboard.R;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeyboardViewInternal extends View implements View.OnClickListener {
    protected static final int NOT_A_KEY = -1;
    private static final String TAG = "KeyboardViewInternal";
    private static final boolean DEBUG = false;
    private static final int[] KEY_DELETE = new int[]{-5};
    private static final int MSG_SHOW_PREVIEW = 1;
    private static final int MSG_REMOVE_PREVIEW = 2;
    private static final int MSG_REPEAT = 3;
    private static final int MSG_LONGPRESS = 4;
    private static final int DELAY_BEFORE_PREVIEW = 0;
    private static final int DELAY_AFTER_PREVIEW = 70;
    private static final int DEBOUNCE_TIME = 70;
    private static final int REPEAT_INTERVAL = 50;
    private static final int REPEAT_START_DELAY = 400;
    private static final int LONG_PRESS_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private static final int MAX_NEARBY_KEYS = 12;
    private static final int MULTI_TAP_INTERVAL = 800;
    private final int[] mCoordinates;
    private final Rect mClipRegion;
    public final KeyboardViewInternal.SwipeTracker mSwipeTracker;
    private final int[] mDistances;
    private final StringBuilder mPreviewLabel;
    private final Rect mDirtyRect;
    protected Keyboard.Key[] mKeys;
    protected int mCurrentKey;
    Handler mHandler;
    private Keyboard mKeyboard;
    private int mCurrentKeyIndex;
    private int mLabelTextSize;
    private int mKeyTextSize;
    private int mKeyTextColor;
    private float mShadowRadius;
    private int mShadowColor;
    private float mBackgroundDimAmount;
    private TextView mPreviewText;
    private PopupWindow mPreviewPopup;
    private int mPreviewTextSizeLarge;
    private int mPreviewOffset;
    private int mPreviewHeight;
    private PopupWindow mPopupKeyboard;
    private boolean mMiniKeyboardOnScreen;
    private View mPopupParent;
    private int mMiniKeyboardOffsetX;
    private int mMiniKeyboardOffsetY;
    private Map<Keyboard.Key, View> mMiniKeyboardCache;
    private KeyboardViewInternal.OnKeyboardActionListener mKeyboardActionListener;
    private int mVerticalCorrection;
    private int mProximityThreshold;
    private boolean mShowPreview;
    private int mLastX;
    private int mLastY;
    public int mStartX;
    public int mStartY;
    private boolean mProximityCorrectOn;
    private Paint mPaint;
    private Rect mPadding;
    private long mDownTime;
    private long mLastMoveTime;
    private int mLastKey;
    private int mLastCodeX;
    private int mLastCodeY;
    public int mDownKey;
    private long mLastKeyTime;
    private long mCurrentKeyTime;
    private GestureDetector mGestureDetector;
    private int mRepeatKeyIndex;
    private int mPopupLayout;
    private boolean mAbortKey;
    private Keyboard.Key mInvalidatedKey;
    public boolean mPossiblePoly;
    public int mSwipeThreshold;
    private int mOldPointerCount;
    private float mOldPointerX;
    private float mOldPointerY;
    private Drawable mKeyBackground;
    private int mLastSentIndex;
    private int mTapCount;
    private long mLastTapTime;
    private boolean mInMultiTap;
    private boolean mDrawPending;
    private Bitmap mBuffer;
    private boolean mKeyboardChanged;
    private Canvas mCanvas;
    private AccessibilityManager mAccessibilityManager;

    public KeyboardViewInternal(Context context, AttributeSet attrs) {
        this(context, attrs, R.attr.tcg_keyboardViewStyle);
    }

    public KeyboardViewInternal(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mCoordinates = new int[2];
        this.mClipRegion = new Rect(0, 0, 0, 0);
        this.mSwipeTracker = new KeyboardViewInternal.SwipeTracker();
        this.mDistances = new int[MAX_NEARBY_KEYS];
        this.mPreviewLabel = new StringBuilder(1);
        this.mDirtyRect = new Rect();
        this.mCurrentKey = -1;
        this.mCurrentKeyIndex = -1;
        this.mShowPreview = true;
        this.mDownKey = -1;
        this.mRepeatKeyIndex = -1;
        this.mOldPointerCount = 1;
        this.init(context, attrs, defStyleAttr, -1);
    }

    public KeyboardViewInternal(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mCoordinates = new int[2];
        this.mClipRegion = new Rect(0, 0, 0, 0);
        this.mSwipeTracker = new KeyboardViewInternal.SwipeTracker();
        this.mDistances = new int[MAX_NEARBY_KEYS];
        this.mPreviewLabel = new StringBuilder(1);
        this.mDirtyRect = new Rect();
        this.mCurrentKey = -1;
        this.mCurrentKeyIndex = -1;
        this.mShowPreview = true;
        this.mDownKey = -1;
        this.mRepeatKeyIndex = -1;
        this.mOldPointerCount = 1;
        this.init(context, attrs, defStyleAttr, defStyleRes);
    }

    @SuppressLint({"CustomViewStyleable"})
    private void init(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        TypedArray a;
        if (defStyleRes == -1) {
            a = context.obtainStyledAttributes(attrs, R.styleable.KeyboardViewInternal);
        } else {
            a = context.obtainStyledAttributes(attrs, R.styleable.KeyboardViewInternal, defStyleAttr, defStyleRes);
        }

        LayoutInflater inflate = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        int previewLayout = 0;
        int n = a.getIndexCount();

        for (int i = 0; i < n; ++i) {
            int attr = a.getIndex(i);
            if (attr == R.styleable.KeyboardViewInternal_tcg_keyBackground) {
                this.mKeyBackground = a.getDrawable(attr);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_verticalCorrection) {
                this.mVerticalCorrection = a.getDimensionPixelOffset(attr, 0);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_keyPreviewLayout) {
                previewLayout = a.getResourceId(attr, 0);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_keyPreviewOffset) {
                this.mPreviewOffset = a.getDimensionPixelOffset(attr, 0);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_keyPreviewHeight) {
                this.mPreviewHeight = a.getDimensionPixelSize(attr, 80);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_keyTextSize) {
                this.mKeyTextSize = a.getDimensionPixelSize(attr, 18);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_keyTextColor) {
                this.mKeyTextColor = a.getColor(attr, -16777216);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_labelTextSize) {
                this.mLabelTextSize = a.getDimensionPixelSize(attr, 14);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_popupLayout) {
                this.mPopupLayout = a.getResourceId(attr, 0);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_shadowColor) {
                this.mShadowColor = a.getColor(attr, 0);
            } else if (attr == R.styleable.KeyboardViewInternal_tcg_shadowRadius) {
                this.mShadowRadius = a.getFloat(attr, 0.0F);
            }
        }

        a.recycle();
        a = this.getContext().obtainStyledAttributes(R.styleable.TcgTheme);
        this.mBackgroundDimAmount = a.getFloat(R.styleable.TcgTheme_tcg_backgroundDimAmount, 0.5F);
        this.mPreviewPopup = new PopupWindow(context);
        if (previewLayout != 0) {
            this.mPreviewText = (TextView) inflate.inflate(previewLayout, (ViewGroup) null);
            this.mPreviewTextSizeLarge = (int) this.mPreviewText.getTextSize();
            this.mPreviewPopup.setContentView(this.mPreviewText);
            this.mPreviewPopup.setBackgroundDrawable((Drawable) null);
        } else {
            this.mShowPreview = false;
        }

        this.mPreviewPopup.setTouchable(false);
        this.mPopupKeyboard = new PopupWindow(context);
        this.mPopupKeyboard.setBackgroundDrawable((Drawable) null);
        this.mPopupParent = this;
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        int keyTextSize = 0;
        this.mPaint.setTextSize((float) keyTextSize);
        this.mPaint.setTextAlign(Paint.Align.CENTER);
        this.mPaint.setAlpha(255);
        this.mPadding = new Rect(0, 0, 0, 0);
        this.mMiniKeyboardCache = new HashMap();
        this.mKeyBackground.getPadding(this.mPadding);
        this.mSwipeThreshold = (int) (500.0F * this.getResources().getDisplayMetrics().density);
        this.mAccessibilityManager = (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
        this.resetMultiTap();
        a.recycle();
    }

    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.initGestureDetector();
        if (this.mHandler == null) {
            this.mHandler = new KeyboardViewInternal.InnerHandler(this);
        }
    }

    private void initGestureDetector() {
        if (this.mGestureDetector == null) {
            KeyboardGestureDetector keyboardGestureDetector = new KeyboardGestureDetector(this);
            this.mGestureDetector = new GestureDetector(getContext(), keyboardGestureDetector);
            this.mGestureDetector.setIsLongpressEnabled(false);
        }
    }

    protected KeyboardViewInternal.OnKeyboardActionListener getOnKeyboardActionListener() {
        return this.mKeyboardActionListener;
    }

    public void setOnKeyboardActionListener(KeyboardViewInternal.OnKeyboardActionListener listener) {
        this.mKeyboardActionListener = listener;
    }

    public Keyboard getKeyboard() {
        return this.mKeyboard;
    }

    public void setKeyboard(Keyboard keyboard) {
        if (this.mKeyboard != null) {
            this.showPreview(-1);
        }

        this.removeMessages();
        this.mKeyboard = keyboard;
        List<Keyboard.Key> keys = this.mKeyboard.getKeys();
        this.mKeys = (Keyboard.Key[]) keys.toArray(new Keyboard.Key[0]);
        this.requestLayout();
        this.mKeyboardChanged = true;
        this.invalidateAllKeys();
        this.computeProximityThreshold(keyboard);
        this.mMiniKeyboardCache.clear();
        this.mAbortKey = true;
    }

    public boolean setShifted(boolean shifted) {
        if (this.mKeyboard != null && this.mKeyboard.setShifted(shifted)) {
            this.invalidateAllKeys();
            return true;
        } else {
            return false;
        }
    }

    public boolean isShifted() {
        return this.mKeyboard != null ? this.mKeyboard.isShifted() : false;
    }

    public boolean isPreviewEnabled() {
        return this.mShowPreview;
    }

    public void setPreviewEnabled(boolean previewEnabled) {
        this.mShowPreview = previewEnabled;
    }

    public void setPopupParent(View v) {
        this.mPopupParent = v;
    }

    public void setPopupOffset(int x, int y) {
        this.mMiniKeyboardOffsetX = x;
        this.mMiniKeyboardOffsetY = y;
        if (this.mPreviewPopup.isShowing()) {
            this.mPreviewPopup.dismiss();
        }

    }

    public boolean isProximityCorrectionEnabled() {
        return this.mProximityCorrectOn;
    }

    public void setProximityCorrectionEnabled(boolean enabled) {
        this.mProximityCorrectOn = enabled;
    }

    public void onClick(View v) {
        this.dismissPopupKeyboard();
    }

    private CharSequence adjustCase(CharSequence label) {
        if (this.mKeyboard.isShifted() && label != null && ((CharSequence) label).length() < 3 && Character.isLowerCase(((CharSequence) label).charAt(0))) {
            label = ((CharSequence) label).toString().toUpperCase();
        }

        return (CharSequence) label;
    }

    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (this.mKeyboard == null) {
            this.setMeasuredDimension(this.getPaddingLeft() + this.getPaddingRight(), this.getPaddingTop() + this.getPaddingBottom());
        } else {
            int width = this.mKeyboard.getMinWidth() + this.getPaddingLeft() + this.getPaddingRight();
            if (MeasureSpec.getSize(widthMeasureSpec) < width + 10) {
                width = MeasureSpec.getSize(widthMeasureSpec);
            }

            this.setMeasuredDimension(width, this.mKeyboard.getHeight() + this.getPaddingTop() + this.getPaddingBottom());
        }

    }

    private void computeProximityThreshold(Keyboard keyboard) {
        if (keyboard != null) {
            Keyboard.Key[] keys = this.mKeys;
            if (keys != null) {
                int length = keys.length;
                int dimensionSum = 0;
                Keyboard.Key[] var5 = keys;
                int var6 = keys.length;

                for (int var7 = 0; var7 < var6; ++var7) {
                    Keyboard.Key key = var5[var7];
                    dimensionSum += Math.min(key.width, key.height) + key.gap;
                }

                if (dimensionSum >= 0 && length != 0) {
                    this.mProximityThreshold = (int) ((float) dimensionSum * 1.4F / (float) length);
                    this.mProximityThreshold *= this.mProximityThreshold;
                }
            }
        }
    }

    public void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (this.mKeyboard != null) {
            this.mKeyboard.resize(w);
        }

        this.mBuffer = null;
    }

    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mDrawPending || this.mBuffer == null || this.mKeyboardChanged) {
            this.onBufferDraw();
        }

        canvas.drawBitmap(this.mBuffer, 0.0F, 0.0F, (Paint) null);
    }

    private void updateCanvas() {
        if (this.mBuffer == null || this.mKeyboardChanged) {
            if (this.mBuffer == null || this.mBuffer.getWidth() != this.getWidth() || this.mBuffer.getHeight() != this.getHeight()) {
                int width = Math.max(1, this.getWidth());
                int height = Math.max(1, this.getHeight());
                this.mBuffer = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                this.mCanvas = new Canvas(this.mBuffer);
            }

            this.invalidateAllKeys();
            this.mKeyboardChanged = false;
        }

    }

    private boolean isDrawSingleKey(Keyboard.Key invalidKey, Canvas canvas, int kbdPaddingLeft, int kbdPaddingTop) {
        Rect clipRegion = this.mClipRegion;
        if (invalidKey != null && canvas.getClipBounds(clipRegion)) {
            return invalidKey.x + kbdPaddingLeft - 1 <= clipRegion.left && invalidKey.y + kbdPaddingTop - 1 <= clipRegion.top &&
                    invalidKey.x + invalidKey.width + kbdPaddingLeft + 1 >= clipRegion.right &&
                    invalidKey.y + invalidKey.height + kbdPaddingTop + 1 >= clipRegion.bottom;
        } else {
            return false;
        }
    }

    private void onBufferDraw() {
        this.updateCanvas();
        if (this.mKeyboard != null) {
            this.mCanvas.save();
            Canvas canvas = this.mCanvas;
            canvas.clipRect(this.mDirtyRect);
            Paint paint = this.mPaint;
            Drawable keyBackground = this.mKeyBackground;
            Rect padding = this.mPadding;
            int kbdPaddingLeft = this.getPaddingLeft();
            int kbdPaddingTop = this.getPaddingTop();
            Keyboard.Key[] keys = this.mKeys;
            Keyboard.Key invalidKey = this.mInvalidatedKey;
            paint.setColor(this.mKeyTextColor);
            boolean drawSingleKey = this.isDrawSingleKey(invalidKey, canvas, kbdPaddingLeft, kbdPaddingTop);
            canvas.drawColor(0, PorterDuff.Mode.CLEAR);
            Keyboard.Key[] var10 = keys;
            int var11 = keys.length;

            for (int var12 = 0; var12 < var11; ++var12) {
                Keyboard.Key key = var10[var12];
                if (!drawSingleKey || invalidKey == key) {
                    int[] drawableState = key.getCurrentDrawableState();
                    keyBackground.setState(drawableState);
                    Rect bounds = keyBackground.getBounds();
                    if (key.width != bounds.right || key.height != bounds.bottom) {
                        keyBackground.setBounds(0, 0, key.width, key.height);
                    }

                    canvas.translate((float) (key.x + kbdPaddingLeft), (float) (key.y + kbdPaddingTop));
                    keyBackground.draw(canvas);
                    String label = key.label == null ? null : this.adjustCase(key.label).toString();
                    if (label != null) {
                        if (label.length() > 1 && key.codes.length < 2) {
                            paint.setTextSize((float) this.mLabelTextSize);
                            paint.setTypeface(Typeface.DEFAULT_BOLD);
                        } else {
                            paint.setTextSize((float) this.mKeyTextSize);
                            paint.setTypeface(Typeface.DEFAULT);
                        }

                        paint.setShadowLayer(this.mShadowRadius, 0.0F, 0.0F, this.mShadowColor);
                        canvas.drawText(label, (float) ((double) (key.width - padding.left - padding.right) / 2.0D + (double) padding.left),
                                (float) ((double) (key.height - padding.top - padding.bottom) / 2.0D +
                                        (double) ((paint.getTextSize() - paint.descent()) / 2.0F) + (double) padding.top), paint);
                        paint.setShadowLayer(0.0F, 0.0F, 0.0F, 0);
                    } else if (key.icon != null) {
                        int drawableX = (key.width - padding.left - padding.right - key.icon.getIntrinsicWidth()) / 2 + padding.left;
                        int drawableY = (key.height - padding.top - padding.bottom - key.icon.getIntrinsicHeight()) / 2 + padding.top;
                        canvas.translate((float) drawableX, (float) drawableY);
                        key.icon.setBounds(0, 0, key.icon.getIntrinsicWidth(), key.icon.getIntrinsicHeight());
                        key.icon.draw(canvas);
                        canvas.translate((float) (-drawableX), (float) (-drawableY));
                    }

                    canvas.translate((float) (-key.x - kbdPaddingLeft), (float) (-key.y - kbdPaddingTop));
                }
            }

            this.mInvalidatedKey = null;
            if (this.mMiniKeyboardOnScreen) {
                paint.setColor((int) (this.mBackgroundDimAmount * 255.0F) << 24);
                canvas.drawRect(0.0F, 0.0F, (float) this.getWidth(), (float) this.getHeight(), paint);
            }

            boolean mShowTouchPoints = true;
            this.mCanvas.restore();
            this.mDrawPending = false;
            this.mDirtyRect.setEmpty();
        }
    }

    private int getKeyIndices(int x, int y, int[] allKeys) {
        Keyboard.Key[] keys = this.mKeys;
        int primaryIndex = -1;
        int closestKey = -1;
        int closestKeyDist = this.mProximityThreshold + 1;
        Arrays.fill(this.mDistances, 2147483647);
        int[] nearestKeyIndices = this.mKeyboard.getNearestKeys(x, y);
        int[] var9 = nearestKeyIndices;
        int var10 = nearestKeyIndices.length;

        label58:
        for (int var11 = 0; var11 < var10; ++var11) {
            int nearestKeyIndex = var9[var11];
            Keyboard.Key key = keys[nearestKeyIndex];
            boolean isInside = key.isInside(x, y);
            if (isInside) {
                primaryIndex = nearestKeyIndex;
            }

            int dist = 0;
            if ((this.mProximityCorrectOn && (dist = key.squaredDistanceFrom(x, y)) < this.mProximityThreshold || isInside) && key.codes[0] > 32) {
                int nCodes = key.codes.length;
                if (dist < closestKeyDist) {
                    closestKeyDist = dist;
                    closestKey = nearestKeyIndex;
                }

                if (allKeys != null) {
                    for (int j = 0; j < this.mDistances.length; ++j) {
                        if (this.mDistances[j] > dist) {
                            System.arraycopy(this.mDistances, j, this.mDistances, j + nCodes, this.mDistances.length - j - nCodes);
                            System.arraycopy(allKeys, j, allKeys, j + nCodes, allKeys.length - j - nCodes);
                            int c = 0;

                            while (true) {
                                if (c >= nCodes) {
                                    continue label58;
                                }

                                allKeys[j + c] = key.codes[c];
                                this.mDistances[j + c] = dist;
                                ++c;
                            }
                        }
                    }
                }
            }
        }

        if (primaryIndex == -1) {
            primaryIndex = closestKey;
        }

        return primaryIndex;
    }

    public void detectAndSendKey(int index, int x, int y, long eventTime) {
        if (index != -1 && index < this.mKeys.length) {
            Keyboard.Key key = this.mKeys[index];
            if (key.text != null) {
                this.mKeyboardActionListener.onText(key.text);
                this.mKeyboardActionListener.onRelease(key, -1);
            } else {
                int code = key.codes[0];
                int[] codes = new int[MAX_NEARBY_KEYS];
                Arrays.fill(codes, -1);
                this.getKeyIndices(x, y, codes);
                if (this.mInMultiTap) {
                    if (this.mTapCount != -1) {
                        this.mKeyboardActionListener.onKey(key, -5, KEY_DELETE);
                    } else {
                        this.mTapCount = 0;
                    }

                    code = key.codes[this.mTapCount];
                }

                this.mKeyboardActionListener.onKey(key, code, codes);
                this.mKeyboardActionListener.onRelease(key, code);
            }

            this.mLastSentIndex = index;
            this.mLastTapTime = eventTime;
        }

    }

    private CharSequence getPreviewText(Keyboard.Key key) {
        if (this.mInMultiTap) {
            this.mPreviewLabel.setLength(0);
            this.mPreviewLabel.append((char) key.codes[Math.max(this.mTapCount, 0)]);
            return this.adjustCase(this.mPreviewLabel);
        } else {
            return this.adjustCase(key.label);
        }
    }

    private void showPreview(int keyIndex) {
        int oldKeyIndex = this.mCurrentKeyIndex;
        PopupWindow previewPopup = this.mPreviewPopup;
        this.mCurrentKeyIndex = keyIndex;
        Keyboard.Key[] keys = this.mKeys;
        if (oldKeyIndex != this.mCurrentKeyIndex) {
            Keyboard.Key newKey;
            int keyCode;
            if (oldKeyIndex != -1 && keys.length > oldKeyIndex) {
                newKey = keys[oldKeyIndex];
                newKey.onReleased(this.mCurrentKeyIndex == -1);
                this.invalidateKey(oldKeyIndex);
                keyCode = newKey.codes[0];
                this.sendAccessibilityEventForUnicodeCharacter(256, keyCode);
                this.sendAccessibilityEventForUnicodeCharacter(65536, keyCode);
            }

            if (this.mCurrentKeyIndex != -1 && keys.length > this.mCurrentKeyIndex) {
                newKey = keys[this.mCurrentKeyIndex];
                newKey.onPressed();
                this.invalidateKey(this.mCurrentKeyIndex);
                keyCode = newKey.codes[0];
                this.sendAccessibilityEventForUnicodeCharacter(0x80, keyCode);
                this.sendAccessibilityEventForUnicodeCharacter(0x7FFE, keyCode);
            }
        }

        if (oldKeyIndex != this.mCurrentKeyIndex && this.mShowPreview) {
            this.mHandler.removeMessages(1);
            if (previewPopup.isShowing() && keyIndex == -1) {
                this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(2), DEBOUNCE_TIME);
            }

            if (keyIndex != -1) {
                if (previewPopup.isShowing() && this.mPreviewText.getVisibility() == View.VISIBLE) {
                    this.showKey(keyIndex);
                } else {
                    this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(1, keyIndex, 0), 0L);
                }
            }
        }

    }

    private void showKey(int keyIndex) {
        PopupWindow previewPopup = this.mPreviewPopup;
        Keyboard.Key[] keys = this.mKeys;
        if (keyIndex >= 0 && keyIndex < this.mKeys.length) {
            Keyboard.Key key = keys[keyIndex];
            if (key.icon != null) {
                this.mPreviewText.setCompoundDrawables((Drawable) null, (Drawable) null, (Drawable) null, key.iconPreview != null ? key.iconPreview : key.icon);
                this.mPreviewText.setText((CharSequence) null);
            } else {
                this.mPreviewText.setCompoundDrawables((Drawable) null, (Drawable) null, (Drawable) null, (Drawable) null);
                this.mPreviewText.setText(this.getPreviewText(key));
                if (key.label.length() > 1 && key.codes.length < 2) {
                    this.mPreviewText.setTextSize(0, (float) this.mKeyTextSize);
                    this.mPreviewText.setTypeface(Typeface.DEFAULT_BOLD);
                } else {
                    this.mPreviewText.setTextSize(0, (float) this.mPreviewTextSizeLarge);
                    this.mPreviewText.setTypeface(Typeface.DEFAULT);
                }
            }

            this.mPreviewText.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            int popupWidth = Math.max(this.mPreviewText.getMeasuredWidth(),
                    key.width + this.mPreviewText.getPaddingLeft() + this.mPreviewText.getPaddingRight());
            int popupHeight = this.mPreviewHeight;
            ViewGroup.LayoutParams lp = this.mPreviewText.getLayoutParams();
            if (lp != null) {
                lp.width = popupWidth;
                lp.height = popupHeight;
            }

            int mPopupPreviewX = key.x - this.mPreviewText.getPaddingLeft() + this.getPaddingLeft();
            int mPopupPreviewY = key.y - popupHeight + this.mPreviewOffset;
            this.mHandler.removeMessages(2);
            this.getLocationInWindow(this.mCoordinates);
            int[] var10000 = this.mCoordinates;
            var10000[0] += this.mMiniKeyboardOffsetX;
            var10000 = this.mCoordinates;
            var10000[1] += this.mMiniKeyboardOffsetY;
            this.mPreviewText.getBackground().setState(EMPTY_STATE_SET);
            mPopupPreviewX += this.mCoordinates[0];
            mPopupPreviewY += this.mCoordinates[1];
            this.getLocationOnScreen(this.mCoordinates);
            if (mPopupPreviewY + this.mCoordinates[1] < 0) {
                if (key.x + key.width <= this.getWidth() / 2) {
                    mPopupPreviewX += (int) ((double) key.width * 2.5D);
                } else {
                    mPopupPreviewX -= (int) ((double) key.width * 2.5D);
                }

                mPopupPreviewY += popupHeight;
            }

            if (previewPopup.isShowing()) {
                previewPopup.update(mPopupPreviewX, mPopupPreviewY, popupWidth, popupHeight);
            } else {
                previewPopup.setWidth(popupWidth);
                previewPopup.setHeight(popupHeight);
                previewPopup.showAtLocation(this.mPopupParent, 0, mPopupPreviewX, mPopupPreviewY);
            }

            this.mPreviewText.setVisibility(View.VISIBLE);
        }
    }

    private void sendAccessibilityEventForUnicodeCharacter(int eventType, int code) {
        if (this.mAccessibilityManager.isEnabled()) {
            AccessibilityEvent event = AccessibilityEvent.obtain(eventType);
            this.onInitializeAccessibilityEvent(event);
            String text;
            switch (code) {
                case -6:
                    text = this.getContext().getString(R.string.keyboardview_keycode_alt);
                    break;
                case -5:
                    text = this.getContext().getString(R.string.keyboardview_keycode_delete);
                    break;
                case -4:
                    text = this.getContext().getString(R.string.keyboardview_keycode_done);
                    break;
                case -3:
                    text = this.getContext().getString(R.string.keyboardview_keycode_cancel);
                    break;
                case -2:
                    text = this.getContext().getString(R.string.keyboardview_keycode_mode_change);
                    break;
                case -1:
                    text = this.getContext().getString(R.string.keyboardview_keycode_shift);
                    break;
                case 0:
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                case 8:
                case 9:
                default:
                    text = String.valueOf((char) code);
                    break;
                case 10:
                    text = this.getContext().getString(R.string.keyboardview_keycode_enter);
            }

            event.getText().add(text);
            this.mAccessibilityManager.sendAccessibilityEvent(event);
        }

    }

    public void invalidateAllKeys() {
        this.mDirtyRect.union(0, 0, this.getWidth(), this.getHeight());
        this.mDrawPending = true;
        this.invalidate();
    }

    public void invalidateKey(int keyIndex) {
        if (this.mKeys != null) {
            if (keyIndex >= 0 && keyIndex < this.mKeys.length) {
                Keyboard.Key key = this.mKeys[keyIndex];
                this.mInvalidatedKey = key;
                this.mDirtyRect.union(key.x + this.getPaddingLeft(), key.y + this.getPaddingTop(), key.x + key.width + this.getPaddingLeft(),
                        key.y + key.height + this.getPaddingTop());
                this.onBufferDraw();
                this.invalidate(key.x + this.getPaddingLeft(), key.y + this.getPaddingTop(), key.x + key.width + this.getPaddingLeft(),
                        key.y + key.height + this.getPaddingTop());
            }
        }
    }

    private void openPopupIfRequired() {
        if (this.mPopupLayout != 0) {
            if (this.mCurrentKey >= 0 && this.mCurrentKey < this.mKeys.length) {
                Keyboard.Key popupKey = this.mKeys[this.mCurrentKey];
                boolean result = this.onLongPress(popupKey);
                if (result) {
                    this.mAbortKey = true;
                    this.showPreview(-1);
                }

            }
        }
    }

    protected boolean onLongPress(Keyboard.Key popupKey) {
        int popupKeyboardId = popupKey.popupResId;
        if (popupKeyboardId != 0) {
            View mMiniKeyboardContainer = (View) this.mMiniKeyboardCache.get(popupKey);
            this.getLocationInWindow(this.mCoordinates);
            int mPopupX = popupKey.x + this.getPaddingLeft();
            int mPopupY = popupKey.y + this.getPaddingTop();
            mPopupX = mPopupX + popupKey.width - mMiniKeyboardContainer.getMeasuredWidth();
            mPopupY -= mMiniKeyboardContainer.getMeasuredHeight();
            int x = mPopupX + mMiniKeyboardContainer.getPaddingRight() + this.mCoordinates[0];
            int y = mPopupY + mMiniKeyboardContainer.getPaddingBottom() + this.mCoordinates[1];
            this.mPopupKeyboard.setContentView(mMiniKeyboardContainer);
            this.mPopupKeyboard.setWidth(mMiniKeyboardContainer.getMeasuredWidth());
            this.mPopupKeyboard.setHeight(mMiniKeyboardContainer.getMeasuredHeight());
            this.mPopupKeyboard.showAtLocation(this, 0, x, y);
            this.mMiniKeyboardOnScreen = true;
            this.invalidateAllKeys();
            return true;
        } else {
            return false;
        }
    }

    public boolean onHoverEvent(MotionEvent event) {
        if (this.mAccessibilityManager.isTouchExplorationEnabled() && event.getPointerCount() == 1) {
            int action = event.getAction();
            switch (action) {
                case 7:
                    event.setAction(2);
                    break;
                case 8:
                default:
                    // TLog.d("KeyboardViewInternal", "do not handle action:" + action);
                    break;
                case 9:
                    event.setAction(0);
                    break;
                case 10:
                    event.setAction(1);
            }

            return this.onTouchEvent(event);
        } else {
            return true;
        }
    }

    @SuppressLint({"ClickableViewAccessibility"})
    public boolean onTouchEvent(MotionEvent me) {
        int pointerCount = me.getPointerCount();
        int action = me.getAction();
        boolean result = false;
        long now = me.getEventTime();
        if (pointerCount != this.mOldPointerCount) {
            MotionEvent down;
            if (pointerCount == 1) {
                down = MotionEvent.obtain(now, now, 0, me.getX(), me.getY(), me.getMetaState());
                result = this.onModifiedTouchEvent(down, false);
                down.recycle();
                if (action == 1) {
                    result = this.onModifiedTouchEvent(me, true);
                }
            } else {
                down = MotionEvent.obtain(now, now, 1, this.mOldPointerX, this.mOldPointerY, me.getMetaState());
                result = this.onModifiedTouchEvent(down, true);
                down.recycle();
            }
        } else if (pointerCount == 1) {
            result = this.onModifiedTouchEvent(me, false);
            this.mOldPointerX = me.getX();
            this.mOldPointerY = me.getY();
        } else {
            result = true;
        }

        this.mOldPointerCount = pointerCount;
        return result;
    }

    private void handleAction() {
    }

    private boolean onModifiedTouchEvent(MotionEvent me, boolean possiblePoly) {
        int touchX = (int) me.getX() - this.getPaddingLeft();
        int touchY = (int) me.getY() - this.getPaddingTop();
        if (touchY >= -this.mVerticalCorrection) {
            touchY += this.mVerticalCorrection;
        }

        int action = me.getAction();
        long eventTime = me.getEventTime();
        int keyIndex = this.getKeyIndices(touchX, touchY, (int[]) null);
        this.mPossiblePoly = possiblePoly;
        if (action == 0) {
            this.mSwipeTracker.clear();
        }

        this.mSwipeTracker.addMovement(me);
        if (this.mAbortKey && action != 0 && action != 3) {
            return true;
        } else if (this.mGestureDetector.onTouchEvent(me)) {
            this.showPreview(-1);
            this.mHandler.removeMessages(3);
            this.mHandler.removeMessages(4);
            return true;
        } else if (this.mMiniKeyboardOnScreen && action != 3) {
            return true;
        } else {
            switch (action) {
                case 0:
                    this.handleActionDown(touchX, touchY, keyIndex, eventTime, me);
                    break;
                case 1:
                    this.handleActionUp(touchX, touchY, keyIndex, eventTime);
                    break;
                case 2:
                    this.handleActionMove(keyIndex, eventTime, me);
                    break;
                case 3:
                    this.removeMessages();
                    this.dismissPopupKeyboard();
                    this.mAbortKey = true;
                    this.showPreview(-1);
                    this.invalidateKey(this.mCurrentKey);
                    break;
                default:
                    // TLog.d("KeyboardViewInternal", "do not handle event:" + me);
            }

            this.mLastX = touchX;
            this.mLastY = touchY;
            return true;
        }
    }

    private void handleActionDown(int touchX, int touchY, int keyIndex, long eventTime, MotionEvent me) {
        this.mAbortKey = false;
        this.mStartX = touchX;
        this.mStartY = touchY;
        this.mLastCodeX = touchX;
        this.mLastCodeY = touchY;
        this.mLastKeyTime = 0L;
        this.mCurrentKeyTime = 0L;
        this.mLastKey = -1;
        this.mCurrentKey = keyIndex;
        this.mDownKey = keyIndex;
        this.mDownTime = me.getEventTime();
        this.mLastMoveTime = this.mDownTime;
        this.checkMultiTap(eventTime, keyIndex);
        this.mKeyboardActionListener.onPress(keyIndex != -1 ? this.mKeys[keyIndex].codes[0] : 0);
        Message msg;
        if (this.mCurrentKey >= 0 && this.mKeys[this.mCurrentKey].repeatable) {
            this.mRepeatKeyIndex = this.mCurrentKey;
            msg = this.mHandler.obtainMessage(3);
            this.mHandler.sendMessageDelayed(msg, REPEAT_START_DELAY);
            this.repeatKey();
            if (this.mAbortKey) {
                this.mRepeatKeyIndex = -1;
                return;
            }
        }

        if (this.mCurrentKey != -1) {
            msg = this.mHandler.obtainMessage(4, me);
            this.mHandler.sendMessageDelayed(msg, (long) LONG_PRESS_TIMEOUT);
        }

        this.showPreview(keyIndex);
    }

    private void handleActionMove(int keyIndex, long eventTime, MotionEvent me) {
        boolean continueLongPress = false;
        if (keyIndex != -1) {
            if (this.mCurrentKey == -1) {
                this.mCurrentKey = keyIndex;
                this.mCurrentKeyTime = eventTime - this.mDownTime;
            } else if (keyIndex == this.mCurrentKey) {
                this.mCurrentKeyTime += eventTime - this.mLastMoveTime;
                continueLongPress = true;
            } else if (this.mRepeatKeyIndex == -1) {
                this.resetMultiTap();
                this.mLastKey = this.mCurrentKey;
                this.mLastCodeX = this.mLastX;
                this.mLastCodeY = this.mLastY;
                this.mLastKeyTime = this.mCurrentKeyTime + eventTime - this.mLastMoveTime;
                this.mCurrentKey = keyIndex;
                this.mCurrentKeyTime = 0L;
            }
        }

        if (!continueLongPress) {
            this.mHandler.removeMessages(4);
            if (keyIndex != -1) {
                Message msg = this.mHandler.obtainMessage(4, me);
                this.mHandler.sendMessageDelayed(msg, (long) LONG_PRESS_TIMEOUT);
            }
        }

        this.showPreview(this.mCurrentKey);
        this.mLastMoveTime = eventTime;
    }

    private void handleActionUp(int touchX, int touchY, int keyIndex, long eventTime) {
        this.removeMessages();
        if (keyIndex == this.mCurrentKey) {
            this.mCurrentKeyTime += eventTime - this.mLastMoveTime;
        } else {
            this.resetMultiTap();
            this.mLastKey = this.mCurrentKey;
            this.mLastKeyTime = this.mCurrentKeyTime + eventTime - this.mLastMoveTime;
            this.mCurrentKey = keyIndex;
            this.mCurrentKeyTime = 0L;
        }

        if (this.mCurrentKeyTime < this.mLastKeyTime && this.mCurrentKeyTime < DELAY_AFTER_PREVIEW && this.mLastKey != -1) {
            this.mCurrentKey = this.mLastKey;
            touchX = this.mLastCodeX;
            touchY = this.mLastCodeY;
        }

        this.showPreview(-1);
        if (this.mRepeatKeyIndex == -1 && !this.mMiniKeyboardOnScreen && !this.mAbortKey) {
            this.detectAndSendKey(this.mCurrentKey, touchX, touchY, eventTime);
        }

        this.invalidateKey(keyIndex);
        this.mRepeatKeyIndex = -1;
    }

    private boolean repeatKey() {
        Keyboard.Key key = this.mKeys[this.mRepeatKeyIndex];
        this.detectAndSendKey(this.mCurrentKey, key.x, key.y, this.mLastTapTime);
        return true;
    }

    protected void swipeRight() {
        this.mKeyboardActionListener.swipeRight();
    }

    protected void swipeLeft() {
        this.mKeyboardActionListener.swipeLeft();
    }

    protected void swipeUp() {
        this.mKeyboardActionListener.swipeUp();
    }

    protected void swipeDown() {
        this.mKeyboardActionListener.swipeDown();
    }

    public void closing() {
        if (this.mPreviewPopup.isShowing()) {
            this.mPreviewPopup.dismiss();
        }

        this.removeMessages();
        this.dismissPopupKeyboard();
        this.mBuffer = null;
        this.mCanvas = null;
        this.mMiniKeyboardCache.clear();
    }

    private void removeMessages() {
        if (this.mHandler != null) {
            this.mHandler.removeMessages(3);
            this.mHandler.removeMessages(4);
            this.mHandler.removeMessages(1);
        }

    }

    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.closing();
    }

    private void dismissPopupKeyboard() {
        if (this.mPopupKeyboard.isShowing()) {
            this.mPopupKeyboard.dismiss();
            this.mMiniKeyboardOnScreen = false;
            this.invalidateAllKeys();
        }

    }

    public boolean handleBack() {
        if (this.mPopupKeyboard.isShowing()) {
            this.dismissPopupKeyboard();
            return true;
        } else {
            return false;
        }
    }

    private void resetMultiTap() {
        this.mLastSentIndex = -1;
        this.mTapCount = 0;
        this.mLastTapTime = -1L;
        this.mInMultiTap = false;
    }

    private void checkMultiTap(long eventTime, int keyIndex) {
        if (keyIndex != -1) {
            Keyboard.Key key = this.mKeys[keyIndex];
            if (key.codes.length > 1) {
                this.mInMultiTap = true;
                if (eventTime < this.mLastTapTime + MULTI_TAP_INTERVAL && keyIndex == this.mLastSentIndex) {
                    this.mTapCount = (this.mTapCount + 1) % key.codes.length;
                } else {
                    this.mTapCount = -1;
                }
            } else {
                if (eventTime > this.mLastTapTime + MULTI_TAP_INTERVAL || keyIndex != this.mLastSentIndex) {
                    this.resetMultiTap();
                }

            }
        }
    }

    public static class SwipeTracker {
        static final int NUM_PAST = 4;
        static final int LONGEST_PAST_TIME = 200;
        final float[] mPastX;
        final float[] mPastY;
        final long[] mPastTime;
        float mYVelocity;
        float mXVelocity;

        private SwipeTracker() {
            this.mPastX = new float[4];
            this.mPastY = new float[4];
            this.mPastTime = new long[4];
        }

        public void clear() {
            this.mPastTime[0] = 0L;
        }

        public void addMovement(MotionEvent ev) {
            long time = ev.getEventTime();
            int N = ev.getHistorySize();

            for (int i = 0; i < N; ++i) {
                this.addPoint(ev.getHistoricalX(i), ev.getHistoricalY(i), ev.getHistoricalEventTime(i));
            }

            addPoint(ev.getX(), ev.getY(), time);
        }

        private void addPoint(float x, float y, long time) {
            int drop = -1;
            long[] pastTime = this.mPastTime;

            int i;
            for (i = 0; i < 4 && pastTime[i] != 0L; ++i) {
                if (pastTime[i] < time - 200L) {
                    drop = i;
                }
            }

            if (i == 4 && drop < 0) {
                drop = 0;
            }

            if (drop == i) {
                --drop;
            }

            float[] pastX = this.mPastX;
            float[] pastY = this.mPastY;
            if (drop >= 0) {
                int start = drop + 1;
                int count = 4 - drop - 1;
                System.arraycopy(pastX, start, pastX, 0, count);
                System.arraycopy(pastY, start, pastY, 0, count);
                System.arraycopy(pastTime, start, pastTime, 0, count);
                i -= drop + 1;
            }

            pastX[i] = x;
            pastY[i] = y;
            pastTime[i] = time;
            ++i;
            if (i < 4) {
                pastTime[i] = 0L;
            }

        }

        public void computeCurrentVelocity(int units) {
            this.computeCurrentVelocity(units, 3.4028235E38F);
        }

        public void computeCurrentVelocity(int units, float maxVelocity) {
            float[] pastX = this.mPastX;
            float[] pastY = this.mPastY;
            long[] pastTime = this.mPastTime;
            float oldestX = pastX[0];
            float oldestY = pastY[0];
            long oldestTime = pastTime[0];
            float accumX = 0.0F;
            float accumY = 0.0F;

            int n;
            for (n = 0; n < 4 && pastTime[n] != 0L; ++n) {
            }

            for (int i = 1; i < n; ++i) {
                int dur = (int) (pastTime[i] - oldestTime);
                if (dur != 0) {
                    float dist = pastX[i] - oldestX;
                    float vel = dist / (float) dur * (float) units;
                    if (accumX == 0.0F) {
                        accumX = vel;
                    } else {
                        accumX = (accumX + vel) * 0.5F;
                    }

                    dist = pastY[i] - oldestY;
                    vel = dist / (float) dur * (float) units;
                    if (accumY == 0.0F) {
                        accumY = vel;
                    } else {
                        accumY = (accumY + vel) * 0.5F;
                    }
                }
            }

            this.mXVelocity = accumX < 0.0F ? Math.max(accumX, -maxVelocity) : Math.min(accumX, maxVelocity);
            this.mYVelocity = accumY < 0.0F ? Math.max(accumY, -maxVelocity) : Math.min(accumY, maxVelocity);
        }

        public float getXVelocity() {
            return this.mXVelocity;
        }

        public float getYVelocity() {
            return this.mYVelocity;
        }
    }

    static class InnerHandler extends Handler {
        public KeyboardViewInternal view;

        public InnerHandler(KeyboardViewInternal view) {
            this.view = view;
        }

        public void handleMessage(Message msg) {
            if (this.view != null && msg != null) {
                switch (msg.what) {
                    case 1:
                        this.view.showKey(msg.arg1);
                        break;
                    case 2:
                        this.view.mPreviewText.setVisibility(View.INVISIBLE);
                        break;
                    case 3:
                        if (this.view.repeatKey()) {
                            Message repeat = Message.obtain(this, 3);
                            this.sendMessageDelayed(repeat, REPEAT_INTERVAL);
                        }
                        break;
                    case 4:
                        this.view.openPopupIfRequired();
                        break;
                    default:
                        // TLog.d("KeyboardViewInternal", "do not handle Message:" + msg + " what:" + msg.what);
                }
            }
        }
    }

    public interface OnKeyboardActionListener {
        void onPress(int var1);

        void onRelease(Keyboard.Key var1, int var2);

        void onKey(Keyboard.Key var1, int var2, int[] var3);

        void onText(CharSequence var1);

        void swipeLeft();

        void swipeRight();

        void swipeDown();

        void swipeUp();
    }
}