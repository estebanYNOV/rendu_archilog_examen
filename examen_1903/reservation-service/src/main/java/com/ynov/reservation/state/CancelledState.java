package com.ynov.reservation.state;

import com.ynov.reservation.model.Reservation;

public class CancelledState implements ReservationState {
    @Override
    public void cancel(Reservation r) {
        // already cancelled - no-op
    }

    @Override
    public void complete(Reservation r) {
        // cannot complete cancelled - no-op
    }
}

