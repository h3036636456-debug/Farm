package com.farm.dto;

import lombok.Data;

@Data
public class PlantRequest {
    private Integer plotIndex;
    private Long cropConfigId;
}
