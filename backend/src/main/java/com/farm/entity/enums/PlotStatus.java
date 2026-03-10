package com.farm.entity.enums;

import java.util.Arrays;

public enum PlotStatus {
    EMPTY("empty"),
    GROWING("growing"),
    MATURE("mature"),
    WITHERED("withered");

    private final String value;

    PlotStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static PlotStatus fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown plot status: " + value));
    }
}

