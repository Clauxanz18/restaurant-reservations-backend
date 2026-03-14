package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TableResponse {
    private Long id;
    private Long restaurantId;
    private Long sectionId;
    private String sectionName;
    private String tableNumber;
    private Integer capacity;
    private Boolean isActive;
}
