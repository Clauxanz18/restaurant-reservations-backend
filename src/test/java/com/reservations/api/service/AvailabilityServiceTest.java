package com.reservations.api.service;

import com.reservations.api.dto.AvailabilityResponse;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private RestaurantTableRepository tableRepository;
    @Mock private RestaurantService restaurantService;

    @InjectMocks private AvailabilityService availabilityService;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = Restaurant.builder()
                .id(1L).name("Test")
                .openingTime(LocalTime.of(10, 0))
                .closingTime(LocalTime.of(22, 0))
                .defaultReservationDuration(90)
                .build();
    }

    @Test
    void returnsFullDayWhenNoReservations() {
        RestaurantTable table = RestaurantTable.builder()
                .id(1L).restaurant(restaurant).capacity(4).isActive(true).build();

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L)).thenReturn(List.of(table));
        when(reservationRepository.findByRestaurantIdAndDateAndStatuses(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());

        LocalDate date = LocalDate.now().plusDays(1);
        AvailabilityResponse response = availabilityService.getAvailability(1L, date, 2);

        assertFalse(response.getAvailableSlots().isEmpty());
        assertEquals(LocalTime.of(10, 0), response.getAvailableSlots().get(0).getStartTime());
    }

    @Test
    void returnsEmptyWhenNoTablesLargeEnough() {
        RestaurantTable smallTable = RestaurantTable.builder()
                .id(1L).restaurant(restaurant).capacity(2).isActive(true).build();

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L)).thenReturn(List.of(smallTable));

        LocalDate date = LocalDate.now().plusDays(1);
        AvailabilityResponse response = availabilityService.getAvailability(1L, date, 6);

        assertTrue(response.getAvailableSlots().isEmpty());
    }
}
