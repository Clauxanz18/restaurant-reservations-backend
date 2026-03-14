package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class AvailabilityResponse {
    private Long restaurantId;
    private String date;
    private Integer partySize;
    private List<TimeSlot> availableSlots;

    @Data
    @Builder
    public static class TimeSlot {
        private LocalTime startTime;
        private LocalTime endTime;
    }
}
