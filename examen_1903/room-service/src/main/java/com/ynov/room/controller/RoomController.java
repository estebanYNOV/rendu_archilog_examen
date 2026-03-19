package com.ynov.room.controller;

import com.ynov.room.model.Room;
import com.ynov.room.repository.RoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    private final RoomRepository roomRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public RoomController(RoomRepository roomRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.roomRepository = roomRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping
    public List<Room> all() {
        return roomRepository.findAll();
    }

    @PostMapping
    public Room create(@RequestBody Room room) {
        return roomRepository.save(room);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> get(@PathVariable Long id) {
        Optional<Room> r = roomRepository.findById(id);
        return r.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Room> update(@PathVariable Long id, @RequestBody Room updated) {
        return roomRepository.findById(id).map(r -> {
            r.setName(updated.getName());
            r.setCity(updated.getCity());
            r.setCapacity(updated.getCapacity());
            r.setType(updated.getType());
            r.setHourlyRate(updated.getHourlyRate());
            r.setAvailable(updated.isAvailable());
            roomRepository.save(r);
            return ResponseEntity.ok(r);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!roomRepository.existsById(id)) return ResponseEntity.notFound().build();
        // publish ROOM_DELETED event
        Map<String, Object> event = Map.of("type", "ROOM_DELETED", "roomId", id);
        kafkaTemplate.send("room-events", event);
        roomRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
