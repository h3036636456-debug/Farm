package com.farm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlessResponse {
    private String oldQuality;
    private String newQuality;
    private Boolean success;
    private Integer remainingCount;
}
