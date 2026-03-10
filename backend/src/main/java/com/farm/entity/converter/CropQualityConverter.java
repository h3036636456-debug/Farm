package com.farm.entity.converter;

import com.farm.entity.enums.CropQuality;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class CropQualityConverter implements AttributeConverter<CropQuality, String> {

    @Override
    public String convertToDatabaseColumn(CropQuality attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public CropQuality convertToEntityAttribute(String dbData) {
        return dbData == null ? null : CropQuality.fromValue(dbData);
    }
}

