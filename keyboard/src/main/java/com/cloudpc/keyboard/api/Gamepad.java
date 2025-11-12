package com.cloudpc.keyboard.api;

import androidx.annotation.NonNull;

public interface Gamepad {

    void onGamepadKey(int key, boolean isDown);

    void onGamepadStick(KeyType keyType, int valueX, int valueY);

    void onGamepadTrigger(KeyType keyType, int valueX, boolean isDown);

    enum KeyType {
        LS {
            @NonNull
            @Override
            public String toString() {
                return "axisleft";
            }
        },
        RS {
            @NonNull
            @Override
            public String toString() {
                return "axisright";
            }
        },
        LT {
            @NonNull
            @Override
            public String toString() {
                return "lt";
            }
        },
        RT {
            @NonNull
            @Override
            public String toString() {
                return "rt";
            }
        };
    }
}
