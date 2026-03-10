package com.farm.entity.converter;

import com.farm.entity.enums.SoilType;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class SoilTypeConverter implements AttributeConverter<SoilType, String> {

    @Override
    public String convertToDatabaseColumn(SoilType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public SoilType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : SoilType.fromValue(dbData);
    }
}

