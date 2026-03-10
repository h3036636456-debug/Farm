package com.farm.entity.enums;

import java.util.Arrays;

public enum WeatherType {
    STORM("storm"),
    THUNDER("thunder"),
    BLIZZARD("blizzard"),
    DROUGHT("drought");

    private final String value;

    WeatherType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static WeatherType fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown weather type: " + value));
    }
}

