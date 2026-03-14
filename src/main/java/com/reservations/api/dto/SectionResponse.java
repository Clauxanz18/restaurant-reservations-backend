package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SectionResponse {
    private Long id;
    private Long restaurantId;
    private String name;
    private String description;
}
