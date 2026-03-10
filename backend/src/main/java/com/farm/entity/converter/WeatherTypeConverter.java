package com.farm.entity.converter;

import com.farm.entity.enums.WeatherType;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class WeatherTypeConverter implements AttributeConverter<WeatherType, String> {

    @Override
    public String convertToDatabaseColumn(WeatherType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public WeatherType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : WeatherType.fromValue(dbData);
    }
}

