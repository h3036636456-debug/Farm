package com.farm.entity.enums;

import java.util.Arrays;

public enum CropType {
    BALANCED("balanced"),
    HIGH_EXP("high_exp"),
    HIGH_COINS("high_coins");

    private final String value;

    CropType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static CropType fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown crop type: " + value));
    }
}

