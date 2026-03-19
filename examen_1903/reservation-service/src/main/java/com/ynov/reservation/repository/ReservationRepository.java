package com.ynov.reservation.repository;

import com.ynov.reservation.model.Reservation;
import com.ynov.reservation.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByRoomIdAndStatusAndStartDateTimeLessThanEqualAndEndDateTimeGreaterThanEqual(Long roomId, ReservationStatus status, LocalDateTime end, LocalDateTime start);
    List<Reservation> findByMemberIdAndStatus(Long memberId, ReservationStatus status);
    List<Reservation> findByRoomIdAndStatus(Long roomId, ReservationStatus status);
}

