package com.reservations.api.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReservationStatusTest {

    @Test
    void pendingCanTransitionToConfirmedOrCancelled() {
        assertTrue(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.CONFIRMED));
        assertTrue(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.CANCELLED));
        assertFalse(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.SEATED));
        assertFalse(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.COMPLETED));
    }

    @Test
    void confirmedCanTransitionToSeatedCancelledOrNoShow() {
        assertTrue(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.SEATED));
        assertTrue(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.CANCELLED));
        assertTrue(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.NO_SHOW));
        assertFalse(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.PENDING));
    }

    @Test
    void seatedCanOnlyTransitionToCompleted() {
        assertTrue(ReservationStatus.SEATED.canTransitionTo(ReservationStatus.COMPLETED));
        assertFalse(ReservationStatus.SEATED.canTransitionTo(ReservationStatus.CANCELLED));
    }

    @Test
    void terminalStatesCannotTransition() {
        for (ReservationStatus target : ReservationStatus.values()) {
            assertFalse(ReservationStatus.COMPLETED.canTransitionTo(target));
            assertFalse(ReservationStatus.CANCELLED.canTransitionTo(target));
            assertFalse(ReservationStatus.NO_SHOW.canTransitionTo(target));
        }
    }
}
