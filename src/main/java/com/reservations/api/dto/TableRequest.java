package com.reservations.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TableRequest {
    @NotNull private Long sectionId;
    @NotBlank private String tableNumber;
    @NotNull @Min(1) private Integer capacity;
    private Boolean isActive;
}
