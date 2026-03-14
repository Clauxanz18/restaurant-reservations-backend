package com.reservations.api.controller;

import com.reservations.api.dto.*;
import com.reservations.api.service.AvailabilityService;
import com.reservations.api.service.ReservationService;
import com.reservations.api.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class PublicRestaurantController {

    private final RestaurantService restaurantService;
    private final ReservationService reservationService;
    private final AvailabilityService availabilityService;

    @GetMapping
    public ResponseEntity<PagedResponse<RestaurantResponse>> listRestaurants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(restaurantService.listRestaurants(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurant(id));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable Long id,
            @RequestParam LocalDate date,
            @RequestParam int partySize) {
        return ResponseEntity.ok(availabilityService.getAvailability(id, date, partySize));
    }

    @PostMapping("/{id}/reservations")
    public ResponseEntity<ReservationResponse> createReservation(
            @PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(id, request));
    }
}
