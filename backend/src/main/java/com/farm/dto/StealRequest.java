package com.farm.dto;

import lombok.Data;

@Data
public class StealRequest {
    private Long friendId;
    private Integer plotIndex;
}
