package com.reservations.api.model;

public enum ReservationStatus {
    PENDING, CONFIRMED, SEATED, COMPLETED, CANCELLED, NO_SHOW;

    public boolean canTransitionTo(ReservationStatus target) {
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == CANCELLED;
            case CONFIRMED -> target == SEATED || target == CANCELLED || target == NO_SHOW;
            case SEATED -> target == COMPLETED;
            case COMPLETED, CANCELLED, NO_SHOW -> false;
        };
    }
}
