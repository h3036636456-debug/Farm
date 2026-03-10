package com.farm.entity.converter;

import com.farm.entity.enums.FriendshipStatus;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class FriendshipStatusConverter implements AttributeConverter<FriendshipStatus, String> {

    @Override
    public String convertToDatabaseColumn(FriendshipStatus attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public FriendshipStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : FriendshipStatus.fromValue(dbData);
    }
}

