package com.ynov.reservation.state;

import com.ynov.reservation.model.Reservation;
import com.ynov.reservation.model.ReservationStatus;
import com.ynov.reservation.repository.ReservationRepository;
import org.springframework.kafka.core.KafkaTemplate;

public class ReservationStateContext {
    private final ReservationRepository repo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ReservationStateContext(ReservationRepository repo, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repo = repo;
        this.kafkaTemplate = kafkaTemplate;
    }

    private ReservationState stateFor(Reservation r) {
        ReservationStatus s = r.getStatus();
        if (s == null) return new ConfirmedState(repo, kafkaTemplate);
        switch (s) {
            case CONFIRMED:
                return new ConfirmedState(repo, kafkaTemplate);
            case CANCELLED:
                return new CancelledState();
            case COMPLETED:
                return new CompletedState();
            default:
                return new ConfirmedState(repo, kafkaTemplate);
        }
    }

    public void cancel(Reservation r) {
        ReservationState st = stateFor(r);
        st.cancel(r);
    }

    public void complete(Reservation r) {
        ReservationState st = stateFor(r);
        st.complete(r);
    }
}

