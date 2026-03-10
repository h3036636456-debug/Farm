package com.farm.entity.enums;

import java.util.Arrays;

public enum SoilType {
    YELLOW("yellow"),
    BLACK("black"),
    RED("red");

    private final String value;

    SoilType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static SoilType fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown soil type: " + value));
    }
}

