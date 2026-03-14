package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Data
@Builder
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String email;
    private String timezone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Integer defaultReservationDuration;
}
