package com.farm.entity.converter;

import com.farm.entity.enums.PlotStatus;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class PlotStatusConverter implements AttributeConverter<PlotStatus, String> {

    @Override
    public String convertToDatabaseColumn(PlotStatus attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public PlotStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : PlotStatus.fromValue(dbData);
    }
}

