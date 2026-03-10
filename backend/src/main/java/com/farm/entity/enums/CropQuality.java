package com.farm.entity.enums;

import java.util.Arrays;

public enum CropQuality {
    NORMAL("normal"),
    GOLDEN("golden"),
    COLORFUL("colorful");

    private final String value;

    CropQuality(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static CropQuality fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown crop quality: " + value));
    }
}

