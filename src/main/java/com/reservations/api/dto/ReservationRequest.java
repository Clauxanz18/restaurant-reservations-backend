package com.reservations.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationRequest {
    private Long restaurantId;
    @NotBlank private String guestName;
    private String guestPhone;
    private String guestEmail;
    @NotNull @Min(1) private Integer partySize;
    @NotNull private LocalDate reservationDate;
    @NotNull private LocalTime startTime;
    private String notes;
}
