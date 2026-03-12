package com.farm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlotResponse {
    private Long id;
    private Integer plotIndex;
    private Boolean unlocked;
    private String soilType;
    private Long cropConfigId;
    private String cropName;
    private String cropQuality;
    private String status;
    private LocalDateTime plantedAt;
    private LocalDateTime lastWateredAt;
    private Integer waterCount;
    private LocalDateTime matureAt;
    private Boolean canWater;
}
