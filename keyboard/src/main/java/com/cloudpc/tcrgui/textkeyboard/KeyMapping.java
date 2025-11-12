package com.cloudpc.tcrgui.textkeyboard;

import android.util.SparseIntArray;

import androidx.annotation.IntegerRes;

import com.gamexigua.watermelon.keyboard.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KeyMapping {

    private SparseIntArray a;
    private SparseIntArray b;

    KeyMapping() {
        getKeyCodeList();
        b();
    }

    private void getKeyCodeList() {
        this.a = new SparseIntArray();
        this.a.put(97, 65);
        this.a.put(98, 66);
        this.a.put(99, 67);
        this.a.put(100, 68);
        this.a.put(101, 69);
        this.a.put(102, 70);
        this.a.put(103, 71);
        this.a.put(104, 72);
        this.a.put(105, 73);
        this.a.put(106, 74);
        this.a.put(107, 75);
        this.a.put(108, 76);
        this.a.put(109, 77);
        this.a.put(110, 78);
        this.a.put(111, 79);
        this.a.put(112, 80);
        this.a.put(113, 81);
        this.a.put(114, 82);
        this.a.put(115, 83);
        this.a.put(116, 84);
        this.a.put(117, 85);
        this.a.put(118, 86);
        this.a.put(119, 87);
        this.a.put(120, 88);
        this.a.put(121, 89);
        this.a.put(122, 90);
        this.a.put(65, 65);
        this.a.put(66, 66);
        this.a.put(67, 67);
        this.a.put(68, 68);
        this.a.put(69, 69);
        this.a.put(70, 70);
        this.a.put(71, 71);
        this.a.put(72, 72);
        this.a.put(73, 73);
        this.a.put(74, 74);
        this.a.put(75, 75);
        this.a.put(76, 76);
        this.a.put(77, 77);
        this.a.put(78, 78);
        this.a.put(79, 79);
        this.a.put(80, 80);
        this.a.put(81, 81);
        this.a.put(82, 82);
        this.a.put(83, 83);
        this.a.put(84, 84);
        this.a.put(85, 85);
        this.a.put(86, 86);
        this.a.put(87, 87);
        this.a.put(88, 88);
        this.a.put(89, 89);
        this.a.put(90, 90);
        this.a.put(48, 48);
        this.a.put(49, 49);
        this.a.put(50, 50);
        this.a.put(51, 51);
        this.a.put(52, 52);
        this.a.put(53, 53);
        this.a.put(54, 54);
        this.a.put(55, 55);
        this.a.put(56, 56);
        this.a.put(57, 57);
        this.a.put(96, 50);
        this.a.put(getInteger(R.integer.key_at), 50);
        this.a.put(getInteger(R.integer.key_symbol_29), 190);
        this.a.put(getInteger(R.integer.key_point), 190);
        this.a.put(getInteger(R.integer.key_symbol_1), 192);
        this.a.put(getInteger(R.integer.key_symbol_2), 192);
        this.a.put(getInteger(R.integer.key_symbol_3), 49);
        this.a.put(getInteger(R.integer.key_symbol_5), 51);
        this.a.put(getInteger(R.integer.key_symbol_33), 52);
        this.a.put(getInteger(R.integer.key_symbol_7), 53);
        this.a.put(getInteger(R.integer.key_symbol_9), 54);
        this.a.put(getInteger(R.integer.key_symbol_10), 55);
        this.a.put(getInteger(R.integer.key_symbol_11), 56);
        this.a.put(getInteger(R.integer.key_symbol_12), 57);
        this.a.put(getInteger(R.integer.key_symbol_13), 48);
        this.a.put(getInteger(R.integer.key_symbol_14), 189);
        this.a.put(getInteger(R.integer.key_symbol_15), 187);
        this.a.put(getInteger(R.integer.key_symbol_16), 189);
        this.a.put(getInteger(R.integer.key_symbol_17), 187);
        this.a.put(getInteger(R.integer.key_symbol_18), 219);
        this.a.put(getInteger(R.integer.key_symbol_19), 221);
        this.a.put(getInteger(R.integer.key_symbol_20), 219);
        this.a.put(getInteger(R.integer.key_symbol_21), 221);
        this.a.put(getInteger(R.integer.key_symbol_22), 220);
        this.a.put(getInteger(R.integer.key_symbol_23), 220);
        this.a.put(getInteger(R.integer.key_symbol_24), 186);
        this.a.put(getInteger(R.integer.key_symbol_25), 186);
        this.a.put(getInteger(R.integer.key_symbol_26), 222);
        this.a.put(getInteger(R.integer.key_symbol_27), 222);
        this.a.put(getInteger(R.integer.key_symbol_30), 188);
        this.a.put(getInteger(R.integer.key_symbol_31), 190);
        this.a.put(getInteger(R.integer.key_symbol_32), 191);
        this.a.put(getInteger(R.integer.key_symbol_6), 191);
        this.a.put(getInteger(R.integer.key_symbol_28), 188);
        this.a.put(32, 32);
        this.a.put(getInteger(R.integer.key_symbol_3001), 27);
        this.a.put(getInteger(R.integer.key_symbol_3002), 17);
        this.a.put(getInteger(R.integer.key_symbol_3003), 18);
        this.a.put(getInteger(R.integer.key_symbol_3004), 16);
        this.a.put(getInteger(R.integer.key_symbol_3005), 19);
        this.a.put(getInteger(R.integer.key_symbol_3006), 93);
        this.a.put(getInteger(R.integer.key_symbol_3007), 94);
        this.a.put(getInteger(R.integer.key_symbol_3009), 91);
        this.a.put(getInteger(R.integer.key_symbol_3010), 36);
        this.a.put(getInteger(R.integer.key_symbol_3011), 35);
        this.a.put(getInteger(R.integer.key_symbol_3012), 44);
        this.a.put(getInteger(R.integer.key_symbol_3013), 145);
        this.a.put(getInteger(R.integer.key_symbol_3014), 146);
        this.a.put(getInteger(R.integer.key_symbol_3015), 45);
        this.a.put(getInteger(R.integer.key_symbol_3016), 46);
        this.a.put(getInteger(R.integer.key_symbol_3017), 33);
        this.a.put(getInteger(R.integer.key_symbol_3018), 34);
        this.a.put(getInteger(R.integer.key_symbol_F1), 112);
        this.a.put(getInteger(R.integer.key_symbol_F2), 113);
        this.a.put(getInteger(R.integer.key_symbol_F3), 114);
        this.a.put(getInteger(R.integer.key_symbol_F4), 115);
        this.a.put(getInteger(R.integer.key_symbol_F5), 116);
        this.a.put(getInteger(R.integer.key_symbol_F6), 117);
        this.a.put(getInteger(R.integer.key_symbol_F7), 118);
        this.a.put(getInteger(R.integer.key_symbol_F8), 119);
        this.a.put(getInteger(R.integer.key_symbol_F9), 120);
        this.a.put(getInteger(R.integer.key_symbol_F10), 121);
        this.a.put(getInteger(R.integer.key_symbol_F11), 122);
        this.a.put(getInteger(R.integer.key_symbol_F12), 123);
        this.a.put(getInteger(R.integer.key_line_feed), 9);
        this.a.put(getInteger(R.integer.key_symbol_tab), 9);
        this.a.put(getInteger(R.integer.key_delete), 8);
        this.a.put(getInteger(R.integer.key_confirm), 13);
        this.a.put(getInteger(R.integer.key_symbol_2034), 37);
        this.a.put(getInteger(R.integer.key_symbol_2035), 39);
        this.a.put(getInteger(R.integer.key_symbol_2036), 38);
        this.a.put(getInteger(R.integer.key_symbol_2037), 40);
        this.a.put(getInteger(R.integer.key_language), 160);
    }

    private void b() {
        this.b = new SparseIntArray();
        this.b.put(getInteger(R.integer.key_line_feed), 1);
        this.b.put(getInteger(R.integer.key_input), 2);
        this.b.put(-3, 5);
        this.b.put(getInteger(R.integer.key_symbol), 6);
        this.b.put(getInteger(R.integer.key_win), 7);
        this.b.put(getInteger(R.integer.key_at), 8);
        this.b.put(getInteger(R.integer.key_point), 9);
        this.b.put(getInteger(R.integer.key_www_point), 10);
        this.b.put(getInteger(R.integer.key_point_com), 11);
        this.b.put(getInteger(R.integer.key_symbol_return), 12);
        this.b.put(getInteger(R.integer.key_symbol_language), 13);
        this.b.put(getInteger(R.integer.key_win_back), 14);
    }

    public List<Integer> getKeyCodeList(int keyCode, boolean isPress) {
        if (checkIsKey(keyCode)) {
            return b(keyCode, isPress);
        }

        ArrayList<Integer> arrayList = new ArrayList<>();
        if (checkKey2(keyCode)) {
            return arrayList;
        }

        if (checkKey(keyCode)) {
            if (isPress) {
                arrayList.add(getKeyCode(getInteger(R.integer.key_symbol_3004)));
                arrayList.add(getKeyCode(keyCode));
            } else {
                arrayList.add(getKeyCode(keyCode));
                arrayList.add(getKeyCode(getInteger(R.integer.key_symbol_3004)));
            }
        } else {
            arrayList.add(getKeyCode(keyCode));
        }
        return arrayList;
    }

    /**
     * 检查是否是按键,因为有一些并不是数字和字母的按键
     */
    private boolean checkIsKey(int keyCode) {
        return (keyCode == getInteger(R.integer.key_input) || keyCode == getInteger(R.integer.key_point_com) ||
                keyCode == getInteger(R.integer.key_www_point) || keyCode == getInteger(R.integer.key_symbol_language) ||
                keyCode == getInteger(R.integer.key_symbol_1018));
    }

    private boolean checkKey2(int keyCode) {
        return Arrays.asList(
                getInteger(R.integer.key_capital),
                -1008,
                getInteger(R.integer.key_symbol_return),
                getInteger(R.integer.key_win_back),
                -3,
                getInteger(R.integer.key_symbol),
                getInteger(R.integer.key_win),
                getInteger(R.integer.key_upturning),
                getInteger(R.integer.key_page_down),
                0
        ).contains(keyCode);

    }

    private List b(int keyCode, boolean isPress) {
        List<Integer> integerList = new ArrayList<>();
        if (keyCode == getInteger(R.integer.key_symbol_1018) || keyCode == getInteger(R.integer.key_symbol_language) || keyCode == getInteger(R.integer.key_input)) {
            if (isPress) {
                integerList.add(getKeyCode(getInteger(R.integer.key_symbol_3002)));
                integerList.add(getKeyCode(getInteger(R.integer.key_symbol_3004)));
            } else {
                integerList.add(getKeyCode(getInteger(R.integer.key_symbol_3004)));
                integerList.add(getKeyCode(getInteger(R.integer.key_symbol_3002)));
            }
        }
        return integerList;
    }

    /**
     * 检查是否包含Key
     *
     * @param paramInt
     * @return
     */
    private int getKeyCode(int paramInt) {
        return (this.a.indexOfKey(paramInt) >= 0) ? this.a.valueAt(this.a.indexOfKey(paramInt)) : getInteger(R.integer.key_unknow);
    }

    public boolean checkKey(int keyCode) {
        List<Integer> integers = Arrays.asList(
                getInteger(R.integer.key_symbol_2),
                getInteger(R.integer.key_symbol_3),
                getInteger(R.integer.key_symbol_4),
                getInteger(R.integer.key_at),
                getInteger(R.integer.key_symbol_5),
                getInteger(R.integer.key_symbol_7),
                getInteger(R.integer.key_symbol_9),
                getInteger(R.integer.key_symbol_10),
                getInteger(R.integer.key_symbol_11),
                getInteger(R.integer.key_symbol_12),
                getInteger(R.integer.key_symbol_13),
                getInteger(R.integer.key_symbol_16),
                getInteger(R.integer.key_symbol_17),
                getInteger(R.integer.key_symbol_20),
                getInteger(R.integer.key_symbol_21),
                getInteger(R.integer.key_symbol_23),
                getInteger(R.integer.key_symbol_25),
                getInteger(R.integer.key_symbol_27),
                getInteger(R.integer.key_symbol_30),
                getInteger(R.integer.key_symbol_31),
                getInteger(R.integer.key_symbol_6),
                getInteger(R.integer.key_symbol_33),
                65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 71, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90
        );

        return integers.contains(keyCode);
    }

    public int b(int paramInt) {
        return (this.b.indexOfKey(paramInt) >= 0) ? this.b.valueAt(this.b.indexOfKey(paramInt)) : getInteger(R.integer.key_unknow);
    }

    private Integer getInteger(@IntegerRes int id) {
        return DLKeyboardUtil.getDefault().getInteger(id);
    }
}
