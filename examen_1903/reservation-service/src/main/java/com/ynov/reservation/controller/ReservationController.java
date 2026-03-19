package com.ynov.reservation.controller;

import com.ynov.reservation.model.Reservation;
import com.ynov.reservation.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<Reservation> reservations() {
        return reservationService.findAll();
    }

    @PostMapping
    public ResponseEntity create(@RequestBody Reservation r) {
        try {
            Reservation saved = reservationService.create(r);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity cancel(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(reservationService.cancel(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity complete(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(reservationService.complete(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

