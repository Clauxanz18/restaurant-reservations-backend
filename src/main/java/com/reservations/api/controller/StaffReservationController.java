package com.reservations.api.controller;

import com.reservations.api.dto.*;
import com.reservations.api.exception.UnauthorizedException;
import com.reservations.api.model.ReservationStatus;
import com.reservations.api.security.SecurityUtils;
import com.reservations.api.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/staff/reservations")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
public class StaffReservationController {

    private final ReservationService reservationService;
    private final SecurityUtils securityUtils;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {
        Long restaurantId = resolveRestaurantId(request.getRestaurantId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(restaurantId, request));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ReservationResponse>> listReservations(
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long scopedRestaurantId = resolveRestaurantId(restaurantId);
        return ResponseEntity.ok(reservationService.listReservations(scopedRestaurantId, date, status, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.ok(reservationService.updateReservation(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ReservationResponse> changeStatus(
            @PathVariable Long id, @Valid @RequestBody StatusChangeRequest request) {
        ReservationStatus newStatus = ReservationStatus.valueOf(request.getStatus());
        return ResponseEntity.ok(reservationService.changeStatus(id, newStatus));
    }

    /**
     * Resolves the restaurant ID based on the user's scope.
     * ADMINs can specify any restaurant. MANAGER/STAFF use their assigned restaurant.
     */
    private Long resolveRestaurantId(Long requestedId) {
        Long scope = securityUtils.getRestaurantScope();
        if (scope == null) {
            // ADMIN — use requested ID, or throw if none provided
            if (requestedId == null) {
                throw new UnauthorizedException("Admin must specify restaurantId");
            }
            return requestedId;
        }
        // Non-admin — ignore requested ID, always use their restaurant
        if (requestedId != null && !requestedId.equals(scope)) {
            throw new UnauthorizedException("Access denied to restaurant: " + requestedId);
        }
        return scope;
    }
}
