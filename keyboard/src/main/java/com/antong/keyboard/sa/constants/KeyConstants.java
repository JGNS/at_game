package com.antong.keyboard.sa.constants;

import java.util.HashMap;
import java.util.Map;

public class KeyConstants {
    public static final Map<Integer, String> keyControl = new HashMap<>();
    public static final Map<Integer, String> keyNumber = new HashMap<>();
    public static final Map<Integer, Boolean> stickKeyMaps = new HashMap<>();

    static {
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkBack.getValue(), "Back");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkTab.getValue(), "Tab");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkReturn.getValue(), "Enter");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkShift.getValue(), "`Shift`");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkControl.getValue(), "Ctrl");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkMenu.getValue(), "Alt");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkCapital.getValue(), "Caps");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkEscape.getValue(), "Esc");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkSpace.getValue(), "Space");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkPrior.getValue(), "PgUp");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNext.getValue(), "PaDn");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkEnd.getValue(), "End");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkHome.getValue(), "Home");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkLeft.getValue(), "←");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkUp.getValue(), "↑");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkRight.getValue(), "→");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkDown.getValue(), "↓");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkInsert.getValue(), "Ins");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkDelete.getValue(), "Del");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey0.getValue(), "0");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey1.getValue(), "1");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey2.getValue(), "2");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey3.getValue(), "3");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey4.getValue(), "4");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey5.getValue(), "5");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey6.getValue(), "6");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey7.getValue(), "7");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey8.getValue(), "8");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKey9.getValue(), "9");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyA.getValue(), "A");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyB.getValue(), "B");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyC.getValue(), "C");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyD.getValue(), "D");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyE.getValue(), "E");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyF.getValue(), "F");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyG.getValue(), "G");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyH.getValue(), "H");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyI.getValue(), "I");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyJ.getValue(), "J");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyK.getValue(), "K");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyL.getValue(), "L");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyM.getValue(), "M");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyN.getValue(), "N");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyO.getValue(), "O");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyP.getValue(), "P");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyQ.getValue(), "Q");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyR.getValue(), "R");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyS.getValue(), "S");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyT.getValue(), "T");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyU.getValue(), "U");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyV.getValue(), "V");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyW.getValue(), "W");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyX.getValue(), "X");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyY.getValue(), "Y");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyKeyZ.getValue(), "Z");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF1.getValue(), "F1");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF2.getValue(), "F2");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF3.getValue(), "F3");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF4.getValue(), "F4");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF5.getValue(), "F5");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF6.getValue(), "F6");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF7.getValue(), "F7");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF8.getValue(), "F8");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF9.getValue(), "F9");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF10.getValue(), "F10");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF11.getValue(), "F11");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkF12.getValue(), "F12");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem1.getValue(), ";");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOemPlus.getValue(), "=");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOemComma.getValue(), ");");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOemMinus.getValue(), "-");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOemPeriod.getValue(), ".");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem2.getValue(), "/");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem3.getValue(), "`");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem4.getValue(), "[");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem5.getValue(), "\\");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem6.getValue(), "]");
        keyControl.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOem7.getValue(), "‘");


        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad0.getValue(), "0");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad1.getValue(), "1");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad2.getValue(), "2");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad3.getValue(), "3");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad4.getValue(), "4");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad5.getValue(), "5");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad6.getValue(), "6");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad7.getValue(), "7");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad8.getValue(), "8");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkNumpad9.getValue(), "9");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkDivide.getValue(), "/");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkMultiply.getValue(), "*");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkSubtract.getValue(), "-");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkAdd.getValue(), "+");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkSeparator.getValue(), "Enter");
        keyNumber.put(HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpKeyVkOemPeriod.getValue(), ".");

        stickKeyMaps.put(GameConstants.rockerUp, false);
        stickKeyMaps.put(GameConstants.rockerDown, false);
        stickKeyMaps.put(GameConstants.rockerLeft, false);
        stickKeyMaps.put(GameConstants.rockerUpLeft, false);
        stickKeyMaps.put(GameConstants.rockerDownLeft, false);
        stickKeyMaps.put(GameConstants.rockerRight, false);
        stickKeyMaps.put(GameConstants.rockerUpRight, false);
        stickKeyMaps.put(GameConstants.rockerDownRight, false);

        // 按钮(除LT/RT，LT/RT不支持连按)
        stickKeyMaps.put(GameConstants.gamepadMenuValue, false);
        stickKeyMaps.put(GameConstants.gamepadSettingValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonAValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonBValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonXValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonYValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonLSValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonLBValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonRSValue, false);
        stickKeyMaps.put(GameConstants.gamepadButtonRBValue, false);
    }

    public static int calStickValue() {
        int value = 0;

        for (Map.Entry<Integer, Boolean> entry : stickKeyMaps.entrySet()) {
            if (entry.getValue())
                value |= entry.getKey();
        }
        return value;
    }

    public static void resetDirectionMap(int value) {
        stickKeyMaps.put(GameConstants.rockerUp, value == GameConstants.rockerUp);
        stickKeyMaps.put(GameConstants.rockerDown, value == GameConstants.rockerDown);
        stickKeyMaps.put(GameConstants.rockerLeft, value == GameConstants.rockerLeft);
        stickKeyMaps.put(GameConstants.rockerUpLeft, value == GameConstants.rockerUpLeft);
        stickKeyMaps.put(GameConstants.rockerDownLeft, value == GameConstants.rockerDownLeft);
        stickKeyMaps.put(GameConstants.rockerRight, value == GameConstants.rockerRight);
        stickKeyMaps.put(GameConstants.rockerUpRight, value == GameConstants.rockerUpRight);
        stickKeyMaps.put(GameConstants.rockerDownRight, value == GameConstants.rockerDownRight);
    }
}
