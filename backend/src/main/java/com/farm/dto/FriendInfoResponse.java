package com.farm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendInfoResponse {
    private Long friendshipId;
    private Long userId;
    private String phone;
    private Integer farmLevel;
    private String status;
    private Boolean incoming;
}
