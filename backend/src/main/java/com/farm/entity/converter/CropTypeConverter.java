package com.farm.entity.converter;

import com.farm.entity.enums.CropType;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class CropTypeConverter implements AttributeConverter<CropType, String> {

    @Override
    public String convertToDatabaseColumn(CropType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public CropType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : CropType.fromValue(dbData);
    }
}

