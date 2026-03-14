package com.reservations.api.service;

import com.reservations.api.dto.ReservationRequest;
import com.reservations.api.dto.ReservationResponse;
import com.reservations.api.exception.BadRequestException;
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
class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private RestaurantTableRepository tableRepository;
    @Mock private RestaurantService restaurantService;

    @InjectMocks private ReservationService reservationService;

    private Restaurant restaurant;
    private Section section;
    private RestaurantTable table2Seats;
    private RestaurantTable table4Seats;

    @BeforeEach
    void setUp() {
        restaurant = Restaurant.builder()
                .id(1L).name("Test Restaurant")
                .openingTime(LocalTime.of(10, 0))
                .closingTime(LocalTime.of(22, 0))
                .defaultReservationDuration(90)
                .timezone("America/Santo_Domingo")
                .build();

        section = Section.builder().id(1L).restaurant(restaurant).name("Main").build();

        table2Seats = RestaurantTable.builder()
                .id(1L).restaurant(restaurant).section(section)
                .tableNumber("T1").capacity(2).isActive(true).build();

        table4Seats = RestaurantTable.builder()
                .id(2L).restaurant(restaurant).section(section)
                .tableNumber("T2").capacity(4).isActive(true).build();
    }

    @Test
    void createReservation_assignsSmallestAvailableTable() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L))
                .thenReturn(List.of(table2Seats, table4Seats));
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(1L, request);

        assertEquals("CONFIRMED", response.getStatus());
        assertEquals("T1", response.getTableNumber());
        assertNotNull(response.getConfirmationCode());
    }

    @Test
    void createReservation_pendingWhenNoTableAvailable() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(6);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L))
                .thenReturn(List.of(table2Seats, table4Seats));

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(1L, request);

        assertEquals("PENDING", response.getStatus());
        assertNull(response.getTableNumber());
    }

    @Test
    void createReservation_rejectsStartTimeOutsideOperatingHours() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(23, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);

        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(1L, request));
    }

    @Test
    void createReservation_requiresPhoneOrEmail() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);

        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(1L, request));
    }

    @Test
    void createReservation_skipsConflictingTable() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L))
                .thenReturn(List.of(table2Seats, table4Seats));

        // table2Seats has a conflict
        Reservation existing = Reservation.builder().id(99L).build();
        when(reservationRepository.findConflictingReservations(
                eq(table2Seats.getId()), any(), any(), any(), any()))
                .thenReturn(List.of(existing));
        // table4Seats is free
        when(reservationRepository.findConflictingReservations(
                eq(table4Seats.getId()), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(1L, request);

        assertEquals("CONFIRMED", response.getStatus());
        assertEquals("T2", response.getTableNumber());
    }
}
