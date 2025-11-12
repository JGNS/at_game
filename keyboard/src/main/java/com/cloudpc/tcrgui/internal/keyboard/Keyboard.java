package com.cloudpc.tcrgui.internal.keyboard;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.util.Xml;

import com.gamexigua.watermelon.keyboard.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import org.xmlpull.v1.XmlPullParserException;

public class Keyboard {
    public static final String TAG = "KeyboardView";
    public static final int EDGE_LEFT = 1;
    public static final int EDGE_RIGHT = 2;
    public static final int EDGE_TOP = 4;
    public static final int EDGE_BOTTOM = 8;
    public static final int KEYCODE_SHIFT = -1;
    public static final int KEYCODE_MODE_CHANGE = -2;
    public static final int KEYCODE_CANCEL = -3;
    public static final int KEYCODE_DONE = -4;
    public static final int KEYCODE_DELETE = -5;
    public static final int KEYCODE_ALT = -6;
    private static final String TAG_KEYBOARD = "com.tencent.tcgui.internal.keyboard.Keyboard";
    private static final String TAG_ROW = "com.tencent.tcgui.internal.keyboard.Keyboard.Row";
    private static final String TAG_KEY = "com.tencent.tcgui.internal.keyboard.Keyboard.Key";
    private static final int GRID_WIDTH = 10;
    private static final int GRID_HEIGHT = 5;
    private static final int GRID_SIZE = 50;
    private final Keyboard.Key[] mShiftKeys;
    private final int[] mShiftKeyIndices;
    private final List<Keyboard.Key> mKeys;
    private final List<Keyboard.Key> mModifierKeys;
    private final int mDisplayWidth;
    private final int mDisplayHeight;
    private final int mKeyboardMode;
    private final ArrayList<Keyboard.Row> rows;
    private int mDefaultHorizontalGap;
    private int mDefaultWidth;
    private int mDefaultHeight;
    private int mDefaultVerticalGap;
    private boolean mShifted;
    private int mTotalHeight;
    private int mTotalWidth;
    private int mCellWidth;
    private int mCellHeight;
    private int[][] mGridNeighbors;
    private int mProximityThreshold;

    public Keyboard(Context context, int xmlLayoutResId) {
        this(context, xmlLayoutResId, 0);
    }

    public Keyboard(Context context, int xmlLayoutResId, int modeId, int width, int height) {
        this.mShiftKeys = new Keyboard.Key[]{null, null};
        this.mShiftKeyIndices = new int[]{-1, -1};
        this.rows = new ArrayList();
        this.mDisplayWidth = width;
        this.mDisplayHeight = height;
        this.mDefaultHorizontalGap = 0;
        this.mDefaultWidth = this.mDisplayWidth / 10;
        this.mDefaultHeight = this.mDisplayWidth / 10;
        this.mDefaultVerticalGap = 0;
        this.mKeys = new ArrayList();
        this.mModifierKeys = new ArrayList();
        this.mKeyboardMode = modeId;
        this.loadKeyboard(context, context.getResources().getXml(xmlLayoutResId));
    }

    public Keyboard(Context context, int xmlLayoutResId, int modeId) {
        this.mShiftKeys = new Keyboard.Key[]{null, null};
        this.mShiftKeyIndices = new int[]{-1, -1};
        this.rows = new ArrayList();
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        this.mDisplayWidth = dm.widthPixels;
        this.mDisplayHeight = dm.heightPixels;
        this.mDefaultHorizontalGap = 0;
        this.mDefaultHeight = this.mDisplayWidth / 10;
        this.mDefaultWidth = this.mDisplayWidth / 10;
        this.mDefaultVerticalGap = 0;
        this.mKeys = new ArrayList();
        this.mModifierKeys = new ArrayList();
        this.mKeyboardMode = modeId;
        this.loadKeyboard(context, context.getResources().getXml(xmlLayoutResId));
    }

    public Keyboard(Context context, int layoutTemplateResId, CharSequence characters, int columns, int horizontalPadding) {
        this(context, layoutTemplateResId);
        int x = 0;
        int y = 0;
        int column = 0;
        this.mTotalWidth = 0;
        Keyboard.Row row = new Keyboard.Row(this);
        row.defaultHeight = this.mDefaultHeight;
        row.defaultWidth = this.mDefaultWidth;
        row.defaultHorizontalGap = this.mDefaultHorizontalGap;
        row.verticalGap = this.mDefaultVerticalGap;
        row.rowEdgeFlags = 12;
        int maxColumns = columns == -1 ? 2147483647 : columns;

        for (int i = 0; i < characters.length(); ++i) {
            if (column >= maxColumns || x + this.mDefaultWidth + horizontalPadding > this.mDisplayWidth) {
                x = 0;
                y += this.mDefaultVerticalGap + this.mDefaultHeight;
                column = 0;
            }

            Keyboard.Key key = new Keyboard.Key(row);
            key.x = x;
            key.y = y;
            char c = characters.charAt(i);
            key.label = String.valueOf(c);
            key.codes = new int[]{c};
            ++column;
            x += key.width + key.gap;
            this.mKeys.add(key);
            row.mKeys.add(key);
            if (x > this.mTotalWidth) {
                this.mTotalWidth = x;
            }
        }

        this.mTotalHeight = y + this.mDefaultHeight;
        this.rows.add(row);
    }

    static int getDimensionOrFraction(TypedArray a, int index, int base, int defValue) {
        TypedValue value = a.peekValue(index);
        if (value == null) {
            return defValue;
        } else if (value.type == 5) {
            return a.getDimensionPixelOffset(index, defValue);
        } else {
            return value.type == 6 ? Math.round(a.getFraction(index, base, base, (float) defValue)) : defValue;
        }
    }

    final void resize(int newWidth) {
        int numRows = this.rows.size();

        for (int rowIndex = 0; rowIndex < numRows; ++rowIndex) {
            Keyboard.Row row = (Keyboard.Row) this.rows.get(rowIndex);
            int numKeys = row.mKeys.size();
            int totalGap = 0;
            int totalWidth = 0;

            int x;
            for (x = 0; x < numKeys; ++x) {
                Keyboard.Key key = (Keyboard.Key) row.mKeys.get(x);
                if (x > 0) {
                    totalGap += key.gap;
                }

                totalWidth += key.width;
            }

            if (totalGap + totalWidth > newWidth) {
                x = 0;
                float scaleFactor = 1.0F;
                if (totalWidth != 0) {
                    scaleFactor = (float) (newWidth - totalGap) / (float) totalWidth;
                }

                for (int keyIndex = 0; keyIndex < numKeys; ++keyIndex) {
                    Keyboard.Key key = (Keyboard.Key) row.mKeys.get(keyIndex);
                    key.width = (int) ((float) key.width * scaleFactor);
                    key.x = x;
                    x += key.width + key.gap;
                }
            }
        }

        this.mTotalWidth = newWidth;
    }

    public List<Keyboard.Key> getKeys() {
        return this.mKeys;
    }

    public List<Keyboard.Key> getModifierKeys() {
        return this.mModifierKeys;
    }

    protected int getHorizontalGap() {
        return this.mDefaultHorizontalGap;
    }

    protected void setHorizontalGap(int gap) {
        this.mDefaultHorizontalGap = gap;
    }

    protected int getVerticalGap() {
        return this.mDefaultVerticalGap;
    }

    protected void setVerticalGap(int gap) {
        this.mDefaultVerticalGap = gap;
    }

    protected int getKeyHeight() {
        return this.mDefaultHeight;
    }

    protected void setKeyHeight(int height) {
        this.mDefaultHeight = height;
    }

    protected int getKeyWidth() {
        return this.mDefaultWidth;
    }

    protected void setKeyWidth(int width) {
        this.mDefaultWidth = width;
    }

    public int getHeight() {
        return this.mTotalHeight;
    }

    public int getMinWidth() {
        return this.mTotalWidth;
    }

    public boolean setShifted(boolean shiftState) {
        Keyboard.Key[] var2 = this.mShiftKeys;
        int var3 = var2.length;

        for (int var4 = 0; var4 < var3; ++var4) {
            Keyboard.Key shiftKey = var2[var4];
            if (shiftKey != null) {
                shiftKey.on = shiftState;
            }
        }

        if (this.mShifted != shiftState) {
            this.mShifted = shiftState;
            return true;
        } else {
            return false;
        }
    }

    public boolean isShifted() {
        return this.mShifted;
    }

    public int[] getShiftKeyIndices() {
        return this.mShiftKeyIndices;
    }

    public int getShiftKeyIndex() {
        return this.mShiftKeyIndices[0];
    }

    private void computeNearestNeighbors() {
        this.mCellWidth = (this.getMinWidth() + 10 - 1) / 10;
        this.mCellHeight = (this.getHeight() + 5 - 1) / 5;
        this.mGridNeighbors = new int[50][];
        int[] indices = new int[this.mKeys.size()];
        int gridWidth = 10 * this.mCellWidth;
        int gridHeight = 5 * this.mCellHeight;

        for (int x = 0; x < gridWidth; x += this.mCellWidth) {
            for (int y = 0; y < gridHeight; y += this.mCellHeight) {
                int count = 0;

                for (int i = 0; i < this.mKeys.size(); ++i) {
                    Keyboard.Key key = (Keyboard.Key) this.mKeys.get(i);
                    if (key.squaredDistanceFrom(x, y) < this.mProximityThreshold ||
                            key.squaredDistanceFrom(x + this.mCellWidth - 1, y) < this.mProximityThreshold ||
                            key.squaredDistanceFrom(x + this.mCellWidth - 1, y + this.mCellHeight - 1) < this.mProximityThreshold ||
                            key.squaredDistanceFrom(x, y + this.mCellHeight - 1) < this.mProximityThreshold) {
                        indices[count++] = i;
                    }
                }

                int[] cell = new int[count];
                System.arraycopy(indices, 0, cell, 0, count);
                this.mGridNeighbors[y / this.mCellHeight * 10 + x / this.mCellWidth] = cell;
            }
        }

    }

    public int[] getNearestKeys(int x, int y) {
        if (this.mGridNeighbors == null) {
            this.computeNearestNeighbors();
        }

        if (x >= 0 && x < this.getMinWidth() && y >= 0 && y < this.getHeight()) {
            int index = y / this.mCellHeight * 10 + x / this.mCellWidth;
            if (index < 50) {
                return this.mGridNeighbors[index];
            }
        }

        return new int[0];
    }

    protected Keyboard.Row createRowFromXml(Resources res, XmlResourceParser parser) {
        return new Keyboard.Row(res, this, parser);
    }

    protected Keyboard.Key createKeyFromXml(Resources res, Keyboard.Row parent, int x, int y, XmlResourceParser parser) {
        return new Keyboard.Key(res, parent, x, y, parser);
    }

    private void loadKeyboard(Context context, XmlResourceParser parser) {
        boolean inKey = false;
        boolean inRow = false;
        int x = 0;
        int y = 0;
        Keyboard.Key key = null;
        Keyboard.Row currentRow = null;
        Resources res = context.getResources();

        int event;
        try {
            while ((event = parser.next()) != 1) {
                if (event != 2) {
                    if (event == 3) {
                        if (inKey) {
                            inKey = false;
                            x += key.gap + key.width;
                            if (x > this.mTotalWidth) {
                                this.mTotalWidth = x;
                            }
                        } else if (inRow) {
                            inRow = false;
                            y += currentRow.verticalGap;
                            y += currentRow.defaultHeight;
                        }
                    }
                } else {
                    String tag = parser.getName();
                    if ("com.tencent.tcgui.internal.keyboard.Keyboard.Row".equals(tag)) {
                        inRow = true;
                        x = 0;
                        currentRow = this.createRowFromXml(res, parser);
                        this.rows.add(currentRow);
                        boolean skipRow = currentRow.mode != 0 && currentRow.mode != this.mKeyboardMode;
                        if (skipRow) {
                            this.skipToEndOfRow(parser);
                            inRow = false;
                        }
                    } else if ("com.tencent.tcgui.internal.keyboard.Keyboard.Key".equals(tag)) {
                        if (currentRow != null) {
                            inKey = true;
                            key = this.createKeyFromXml(res, currentRow, x, y, parser);
                            this.mKeys.add(key);
                            if (key.codes[0] == -1) {
                                for (int i = 0; i < this.mShiftKeys.length; ++i) {
                                    if (this.mShiftKeys[i] == null) {
                                        this.mShiftKeys[i] = key;
                                        this.mShiftKeyIndices[i] = this.mKeys.size() - 1;
                                        break;
                                    }
                                }

                                this.mModifierKeys.add(key);
                            } else if (key.codes[0] == -6) {
                                this.mModifierKeys.add(key);
                            }

                            currentRow.mKeys.add(key);
                        }
                    } else if ("com.tencent.tcgui.internal.keyboard.Keyboard".equals(tag)) {
                        this.parseKeyboardAttributes(res, parser);
                    }
                }
            }
        } catch (XmlPullParserException | IOException var14) {
            // TLog.e("KeyboardView", "Parse error:" + var14);
        }

        this.mTotalHeight = y - this.mDefaultVerticalGap;
    }

    private void skipToEndOfRow(XmlResourceParser parser) throws XmlPullParserException, IOException {
        int event;
        while ((event = parser.next()) != 1 && (event != 3 || !parser.getName().equals("com.tencent.tcgui.internal.keyboard.Keyboard.Row"))) {
        }

    }

    private void parseKeyboardAttributes(Resources res, XmlResourceParser parser) {
        TypedArray a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.TcgKeyboard);
        this.mDefaultWidth = getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_keyWidth, this.mDisplayWidth, this.mDisplayWidth / 10);
        this.mDefaultHeight = getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_keyHeight, this.mDisplayHeight, 50);
        this.mDefaultHorizontalGap = getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_horizontalGap, this.mDisplayWidth, 0);
        this.mDefaultVerticalGap = getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_verticalGap, this.mDisplayHeight, 0);
        float SEARCH_DISTANCE = 1.8F;
        this.mProximityThreshold = (int) ((float) this.mDefaultWidth * 1.8F);
        this.mProximityThreshold *= this.mProximityThreshold;
        a.recycle();
    }

    public static class Key {
        private static final int[] KEY_STATE_NORMAL_ON = new int[]{16842911, 16842912};
        private static final int[] KEY_STATE_PRESSED_ON = new int[]{16842919, 16842911, 16842912};
        private static final int[] KEY_STATE_NORMAL_OFF = new int[]{16842911};
        private static final int[] KEY_STATE_PRESSED_OFF = new int[]{16842919, 16842911};
        private static final int[] KEY_STATE_NORMAL = new int[0];
        private static final int[] KEY_STATE_PRESSED = new int[]{16842919};
        private final Keyboard keyboard;
        public int[] codes;
        public CharSequence label;
        public Drawable icon;
        public Drawable iconPreview;
        public int width;
        public int height;
        public int gap;
        public boolean sticky;
        public int x;
        public int y;
        public boolean pressed;
        public boolean on;
        public CharSequence text;
        public int edgeFlags;
        public boolean modifier;
        public int popupResId;
        public boolean repeatable;

        public Key(Keyboard.Row parent) {
            this.keyboard = parent.parent;
            this.height = parent.defaultHeight;
            this.width = parent.defaultWidth;
            this.gap = parent.defaultHorizontalGap;
            this.edgeFlags = parent.rowEdgeFlags;
        }

        public Key(Resources res, Keyboard.Row parent, int x, int y, XmlResourceParser parser) {
            this(parent);
            this.x = x;
            this.y = y;
            TypedArray a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.TcgKeyboard);
            this.width = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_keyWidth, this.keyboard.mDisplayWidth, parent.defaultWidth);
            this.height = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_keyHeight, this.keyboard.mDisplayHeight, parent.defaultHeight);
            this.gap = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_horizontalGap, this.keyboard.mDisplayWidth, parent.defaultHorizontalGap);
            a.recycle();
            a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.Tcg_Keyboard_Key);
            this.x += this.gap;
            TypedValue codesValue = new TypedValue();
            a.getValue(R.styleable.Tcg_Keyboard_Key_tcg_codes, codesValue);
            if (codesValue.type != 16 && codesValue.type != 17) {
                if (codesValue.type == 3) {
                    this.codes = this.parseCSV(codesValue.string.toString());
                }
            } else {
                this.codes = new int[]{codesValue.data};
            }

            this.iconPreview = a.getDrawable(R.styleable.Tcg_Keyboard_Key_tcg_iconPreview);
            if (this.iconPreview != null) {
                this.iconPreview.setBounds(0, 0, this.iconPreview.getIntrinsicWidth(), this.iconPreview.getIntrinsicHeight());
            }

            this.popupResId = a.getResourceId(R.styleable.Tcg_Keyboard_Key_tcg_popupKeyboard, 0);
            this.repeatable = a.getBoolean(R.styleable.Tcg_Keyboard_Key_tcg_isRepeatable, false);
            this.modifier = a.getBoolean(R.styleable.Tcg_Keyboard_Key_tcg_isModifier, false);
            this.sticky = a.getBoolean(R.styleable.Tcg_Keyboard_Key_tcg_isSticky, false);
            this.edgeFlags = a.getInt(R.styleable.Tcg_Keyboard_Key_tcg_keyEdgeFlags, 0);
            this.edgeFlags |= parent.rowEdgeFlags;
            this.icon = a.getDrawable(R.styleable.Tcg_Keyboard_Key_keyIcon);
            if (this.icon != null) {
                this.icon.setBounds(0, 0, this.icon.getIntrinsicWidth(), this.icon.getIntrinsicHeight());
            }

            this.label = a.getText(R.styleable.Tcg_Keyboard_Key_tcg_keyLabel);
            this.text = a.getText(R.styleable.Tcg_Keyboard_Key_tcg_keyOutputText);
            if (this.codes == null && !TextUtils.isEmpty(this.label)) {
                this.codes = new int[]{this.label.charAt(0)};
            }

            a.recycle();
        }

        public void onPressed() {
            this.pressed = !this.pressed;
        }

        public void onReleased(boolean inside) {
            this.pressed = !this.pressed;
            if (this.sticky && inside) {
                this.on = !this.on;
            }

        }

        int[] parseCSV(String value) {
            int count = 0;
            int lastIndex = 0;
            if (value.length() > 0) {
                ++count;

                while ((lastIndex = value.indexOf(",", lastIndex + 1)) > 0) {
                    ++count;
                }
            }

            int[] values = new int[count];
            count = 0;
            StringTokenizer st = new StringTokenizer(value, ",");

            while (st.hasMoreTokens()) {
                try {
                    values[count++] = Integer.parseInt(st.nextToken());
                } catch (NumberFormatException var7) {
                    // TLog.e("KeyboardView", "Error parsing keycodes " + value);
                }
            }

            return values;
        }

        public boolean isInside(int x, int y) {
            boolean leftEdge = (this.edgeFlags & 1) > 0;
            boolean rightEdge = (this.edgeFlags & 2) > 0;
            boolean topEdge = (this.edgeFlags & 4) > 0;
            boolean bottomEdge = (this.edgeFlags & 8) > 0;
            return (x >= this.x || leftEdge && x <= this.x + this.width) && (x < this.x + this.width || rightEdge && x >= this.x) &&
                    (y >= this.y || topEdge && y <= this.y + this.height) && (y < this.y + this.height || bottomEdge && y >= this.y);
        }

        public int squaredDistanceFrom(int x, int y) {
            int xDist = this.x + this.width / 2 - x;
            int yDist = this.y + this.height / 2 - y;
            return xDist * xDist + yDist * yDist;
        }

        public int[] getCurrentDrawableState() {
            int[] states = KEY_STATE_NORMAL;
            if (this.on) {
                if (this.pressed) {
                    states = KEY_STATE_PRESSED_ON;
                } else {
                    states = KEY_STATE_NORMAL_ON;
                }
            } else if (this.sticky) {
                if (this.pressed) {
                    states = KEY_STATE_PRESSED_OFF;
                } else {
                    states = KEY_STATE_NORMAL_OFF;
                }
            } else if (this.pressed) {
                states = KEY_STATE_PRESSED;
            }

            return states;
        }
    }

    public static class Row {
        private final Keyboard parent;
        public int defaultWidth;
        public int defaultHeight;
        public int defaultHorizontalGap;
        public int verticalGap;
        public int rowEdgeFlags;
        public int mode;
        ArrayList<Keyboard.Key> mKeys = new ArrayList<>();

        public Row(Keyboard parent) {
            this.parent = parent;
        }

        public Row(Resources res, Keyboard parent, XmlResourceParser parser) {
            this.parent = parent;
            TypedArray a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.TcgKeyboard);
            this.defaultWidth = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_keyWidth, parent.mDisplayWidth, parent.mDefaultWidth);
            this.defaultHeight = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_keyHeight, parent.mDisplayHeight, parent.mDefaultHeight);
            this.defaultHorizontalGap = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_horizontalGap, parent.mDisplayWidth,
                    parent.mDefaultHorizontalGap);
            this.verticalGap = Keyboard.getDimensionOrFraction(a, R.styleable.TcgKeyboard_tcg_verticalGap, parent.mDisplayHeight, parent.mDefaultVerticalGap);
            a.recycle();
            a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.Tcg_Keyboard_Row);
            this.rowEdgeFlags = a.getInt(R.styleable.Tcg_Keyboard_Row_tcg_rowEdgeFlags, 0);
            this.mode = a.getResourceId(R.styleable.Tcg_Keyboard_Row_tcg_keyboardMode, 0);
            a.recycle();
        }
    }
}