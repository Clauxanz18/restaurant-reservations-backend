package com.reservations.api.service;

import com.reservations.api.dto.AvailabilityResponse;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    private static final int SLOT_INCREMENT_MINUTES = 30;
    private static final List<ReservationStatus> BLOCKING_STATUSES =
            List.of(ReservationStatus.CONFIRMED, ReservationStatus.SEATED);

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date, int partySize) {
        Restaurant restaurant = restaurantService.findById(restaurantId);

        List<RestaurantTable> eligibleTables = tableRepository.findByRestaurantIdAndIsActiveTrue(restaurantId)
                .stream()
                .filter(t -> t.getCapacity() >= partySize)
                .toList();

        if (eligibleTables.isEmpty()) {
            return buildResponse(restaurantId, date, partySize, Collections.emptyList());
        }

        List<Reservation> existingReservations = reservationRepository
                .findByRestaurantIdAndDateAndStatuses(restaurantId, date, BLOCKING_STATUSES);

        int duration = restaurant.getDefaultReservationDuration();
        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();

        List<AvailabilityResponse.TimeSlot> slots = new ArrayList<>();
        LocalTime slotStart = open;

        while (!slotStart.plusMinutes(duration).isAfter(close)) {
            final LocalTime currentSlotStart = slotStart;
            LocalTime slotEnd = slotStart.plusMinutes(duration);

            boolean tableAvailable = eligibleTables.stream().anyMatch(table ->
                    existingReservations.stream()
                            .filter(r -> r.getTable() != null && r.getTable().getId().equals(table.getId()))
                            .noneMatch(r -> r.getStartTime().isBefore(slotEnd) && r.getEndTime().isAfter(currentSlotStart))
            );

            if (tableAvailable) {
                slots.add(AvailabilityResponse.TimeSlot.builder()
                        .startTime(slotStart)
                        .endTime(slotEnd)
                        .build());
            }

            slotStart = slotStart.plusMinutes(SLOT_INCREMENT_MINUTES);
        }

        return buildResponse(restaurantId, date, partySize, slots);
    }

    private AvailabilityResponse buildResponse(Long restaurantId, LocalDate date, int partySize,
                                                List<AvailabilityResponse.TimeSlot> slots) {
        return AvailabilityResponse.builder()
                .restaurantId(restaurantId)
                .date(date.toString())
                .partySize(partySize)
                .availableSlots(slots)
                .build();
    }
}
