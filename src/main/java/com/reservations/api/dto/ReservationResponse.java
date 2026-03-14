package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class ReservationResponse {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private Long tableId;
    private String tableNumber;
    private String confirmationCode;
    private String guestName;
    private String guestPhone;
    private String guestEmail;
    private Integer partySize;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private String notes;
    private LocalDateTime createdOn;
}
