package com.ynov.room.listener;

import com.ynov.room.model.Room;
import com.ynov.room.repository.RoomRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class RoomEventListener {
    private final RoomRepository roomRepository;

    public RoomEventListener(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @KafkaListener(topics = "reservation-events", groupId = "room-service-group")
    public void handle(Map<String, Object> event) {
        if (event == null || event.get("type") == null) return;
        String type = event.get("type").toString();
        Object roomIdObj = event.get("roomId");
        if (roomIdObj == null) return;
        Long roomId = ((Number) roomIdObj).longValue();

        Optional<Room> opt = roomRepository.findById(roomId);
        if (opt.isEmpty()) return;
        Room room = opt.get();

        switch (type) {
            case "RESERVATION_CREATED":
                room.setAvailable(false);
                roomRepository.save(room);
                break;
            case "RESERVATION_CANCELLED":
            case "RESERVATION_COMPLETED":
                room.setAvailable(true);
                roomRepository.save(room);
                break;
            default:
                break;
        }
    }
}

