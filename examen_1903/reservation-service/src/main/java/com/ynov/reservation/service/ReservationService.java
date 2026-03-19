package com.ynov.reservation.service;

import com.ynov.reservation.model.Reservation;
import com.ynov.reservation.model.ReservationStatus;
import com.ynov.reservation.repository.ReservationRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ReservationService(ReservationRepository reservationRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.reservationRepository = reservationRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Reservation create(Reservation r) {
        String roomUrl = "http://room-service:8100/rooms/" + r.getRoomId();
        Map room = restTemplate.getForObject(roomUrl, Map.class);
        if (room == null || Boolean.FALSE.equals(room.get("available"))) {
            throw new IllegalStateException("Room not available");
        }

        String memberUrl = "http://member-service:8101/members/" + r.getMemberId();
        Map member = restTemplate.getForObject(memberUrl, Map.class);
        if (member == null || Boolean.TRUE.equals(member.get("suspended"))) {
            throw new IllegalStateException("Member suspended or not found");
        }

        LocalDateTime start = r.getStartDateTime();
        LocalDateTime end = r.getEndDateTime();
        List existing = reservationRepository.findByRoomIdAndStatusAndStartDateTimeLessThanEqualAndEndDateTimeGreaterThanEqual(
                r.getRoomId(), ReservationStatus.CONFIRMED, end, start
        );
        if (!existing.isEmpty()) throw new IllegalStateException("Room already booked on this slot");

        r.setStatus(ReservationStatus.CONFIRMED);
        Reservation saved = reservationRepository.save(r);

        Map event = Map.of("type", "RESERVATION_CREATED", "reservationId", saved.getId(), "roomId", saved.getRoomId(), "memberId", saved.getMemberId());
        kafkaTemplate.send("reservation-events", event);

        List memberActive = reservationRepository.findByMemberIdAndStatus(r.getMemberId(), ReservationStatus.CONFIRMED);
        Integer max = (Integer) member.get("maxConcurrentBookings");
        if (max != null && memberActive.size() >= max) {
            Map suspend = Map.of("type", "SUSPEND_MEMBER", "memberId", r.getMemberId());
            kafkaTemplate.send("member-events", suspend);
        }

        return saved;
    }

    public Reservation cancel(Long id) {
        Reservation res = reservationRepository.findById(id).orElseThrow();
        res.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(res);
        Map event = Map.of("type", "RESERVATION_CANCELLED", "reservationId", res.getId(), "memberId", res.getMemberId(), "roomId", res.getRoomId());
        kafkaTemplate.send("reservation-events", event);

        List memberActive = reservationRepository.findByMemberIdAndStatus(res.getMemberId(), ReservationStatus.CONFIRMED);
        String memberUrl = "http://member-service:8101/members/" + res.getMemberId();
        Map member = restTemplate.getForObject(memberUrl, Map.class);
        if (member != null) {
            Integer max = (Integer) member.get("maxConcurrentBookings");
            if (max != null && memberActive.size() < max) {
                Map unsuspend = Map.of("type", "UNSUSPEND_MEMBER", "memberId", res.getMemberId());
                kafkaTemplate.send("member-events", unsuspend);
            }
        }

        return res;
    }

    public Reservation complete(Long id) {
        Reservation res = reservationRepository.findById(id).orElseThrow();
        res.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(res);
        Map event = Map.of("type", "RESERVATION_COMPLETED", "reservationId", res.getId(), "memberId", res.getMemberId(), "roomId", res.getRoomId());
        kafkaTemplate.send("reservation-events", event);

        List memberActive = reservationRepository.findByMemberIdAndStatus(res.getMemberId(), ReservationStatus.CONFIRMED);
        String memberUrl = "http://member-service:8101/members/" + res.getMemberId();
        Map member = restTemplate.getForObject(memberUrl, Map.class);
        if (member != null) {
            Integer max = (Integer) member.get("maxConcurrentBookings");
            if (max != null && memberActive.size() < max) {
                Map unsuspend = Map.of("type", "UNSUSPEND_MEMBER", "memberId", res.getMemberId());
                kafkaTemplate.send("member-events", unsuspend);
            }
        }

        return res;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @org.springframework.kafka.annotation.KafkaListener(topics = "room-events", groupId = "reservation-service-group")
    public void handleRoomEvents(java.util.Map<String, Object> event) {
        if (event == null || event.get("type") == null) return;
        if ("ROOM_DELETED".equals(event.get("type"))) {
            Long roomId = ((Number) event.get("roomId")).longValue();
            List<Reservation> affected = reservationRepository.findByRoomIdAndStatus(roomId, ReservationStatus.CONFIRMED);
            for (Reservation r : affected) {
                r.setStatus(ReservationStatus.CANCELLED);
                reservationRepository.save(r);
                Map ev = Map.of("type", "RESERVATION_CANCELLED", "reservationId", r.getId(), "roomId", roomId);
                kafkaTemplate.send("reservation-events", ev);
            }
        }
    }

    @org.springframework.kafka.annotation.KafkaListener(topics = "member-events", groupId = "reservation-service-group")
    public void handleMemberEvents(java.util.Map<String, Object> event) {
        if (event == null || event.get("type") == null) return;
        if ("MEMBER_DELETED".equals(event.get("type"))) {
            Long memberId = ((Number) event.get("memberId")).longValue();
            List<Reservation> affected = reservationRepository.findByMemberIdAndStatus(memberId, ReservationStatus.CONFIRMED);
            for (Reservation r : affected) {
                reservationRepository.delete(r);
            }
        }
    }
}
