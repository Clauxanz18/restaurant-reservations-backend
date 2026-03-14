package com.reservations.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class RestaurantRequest {
    @NotBlank private String name;
    @NotBlank private String address;
    private String phone;
    private String email;
    @NotBlank private String timezone;
    @NotNull private LocalTime openingTime;
    @NotNull private LocalTime closingTime;
    @NotNull private Integer defaultReservationDuration;
}
