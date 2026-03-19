package com.ynov.reservation.state;

import com.ynov.reservation.model.Reservation;
import com.ynov.reservation.model.ReservationStatus;
import com.ynov.reservation.repository.ReservationRepository;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Map;

public class ConfirmedState implements ReservationState {
    private final ReservationRepository repo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ConfirmedState(ReservationRepository repo, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repo = repo;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void cancel(Reservation r) {
        r.setStatus(ReservationStatus.CANCELLED);
        repo.save(r);
        Map event = Map.of("type", "RESERVATION_CANCELLED", "reservationId", r.getId(), "memberId", r.getMemberId(), "roomId", r.getRoomId());
        kafkaTemplate.send("reservation-events", event);
    }

    @Override
    public void complete(Reservation r) {
        r.setStatus(ReservationStatus.COMPLETED);
        repo.save(r);
        Map event = Map.of("type", "RESERVATION_COMPLETED", "reservationId", r.getId(), "memberId", r.getMemberId(), "roomId", r.getRoomId());
        kafkaTemplate.send("reservation-events", event);
    }
}

