package com.smartcampus.parking.controller;

import com.smartcampus.parking.dto.*;
import com.smartcampus.parking.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    public ReservationController(ReservationService reservationService) { this.reservationService = reservationService; }

    @GetMapping("/my")
    public List<ReservationResponse> mine(Authentication auth) { return reservationService.myReservations(auth.getName()); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(Authentication auth, @Valid @RequestBody CreateReservationRequest request) { return reservationService.create(auth.getName(), request); }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(Authentication auth, @PathVariable Long id) { reservationService.cancel(auth.getName(), id); }
}
