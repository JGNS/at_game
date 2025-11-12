package com.cloudpc.keyboard.api;

import androidx.annotation.NonNull;

public interface Mouse {

    void onMouseScroll(float delta);

    void onMouseKey(KeyType mouseKeyType, boolean isDown);

    enum KeyType {
        LEFT {
            @NonNull
            @Override
            public String toString() {
                return "mouseleft";
            }
        },
        RIGHT {
            @NonNull
            @Override
            public String toString() {
                return "mouseright";
            }
        },
        MIDDLE {
            @NonNull
            @Override
            public String toString() {
                return "mousemiddle";
            }
        },
        FORWARD {
            @NonNull
            @Override
            public String toString() {
                return "mouseforward";
            }
        },
        BACKWARD {
            @NonNull
            @Override
            public String toString() {
                return "mousebackward";
            }
        };
    }
}
