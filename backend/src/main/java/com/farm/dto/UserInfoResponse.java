package com.farm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {
    private Long id;
    private String phone;
    private Integer farmLevel;
    private Long farmExp;
    private Long farmCoins;
    private Integer blessingCount;
}
