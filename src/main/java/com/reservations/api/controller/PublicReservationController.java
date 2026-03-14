package com.reservations.api.controller;

import com.reservations.api.dto.ReservationResponse;
import com.reservations.api.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class PublicReservationController {

    private final ReservationService reservationService;

    @GetMapping("/{confirmationCode}")
    public ResponseEntity<ReservationResponse> getByConfirmationCode(
            @PathVariable String confirmationCode) {
        return ResponseEntity.ok(reservationService.getByConfirmationCode(confirmationCode));
    }

    @PatchMapping("/{confirmationCode}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(
            @PathVariable String confirmationCode) {
        return ResponseEntity.ok(reservationService.cancelByConfirmationCode(confirmationCode));
    }
}
