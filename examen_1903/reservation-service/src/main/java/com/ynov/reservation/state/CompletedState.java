package com.ynov.reservation.state;

import com.ynov.reservation.model.Reservation;

public class CompletedState implements ReservationState {
    @Override
    public void cancel(Reservation r) {
        // cannot cancel completed - no-op
    }

    @Override
    public void complete(Reservation r) {
        // already completed - no-op
    }
}

