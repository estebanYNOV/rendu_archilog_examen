package com.ynov.reservation.state;

import com.ynov.reservation.model.Reservation;

public interface ReservationState {
    void cancel(Reservation r);
    void complete(Reservation r);
}

