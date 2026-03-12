package com.farm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeedResponse {
    private Long id;
    private String name;
    private Integer levelRequired;
    private Integer baseMatureMinutes;
    private Integer seedCost;
    private Integer harvestExp;
    private Integer harvestCoins;
    private String cropType;
}
