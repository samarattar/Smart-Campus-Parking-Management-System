package com.smartcampus.parking.service;

import com.smartcampus.parking.dto.CreateReservationRequest;
import com.smartcampus.parking.dto.ReservationResponse;
import com.smartcampus.parking.entity.*;
import com.smartcampus.parking.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final ParkingSpotRepository spotRepository;

    public ReservationService(ReservationRepository reservationRepository, UserRepository userRepository, ParkingSpotRepository spotRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.spotRepository = spotRepository;
    }

    public List<ReservationResponse> myReservations(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return reservationRepository.findByUserId(user.getId()).stream()
                .map(r -> new ReservationResponse(r.getId(), r.getSpot().getSpotNumber(), r.getSpot().getZoneName(), r.getReservationTime(), r.getStatus())).toList();
    }

    @Transactional
    public ReservationResponse create(String email, CreateReservationRequest request) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        ParkingSpot spot = spotRepository.findById(request.spotId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parking spot not found"));
        if (spot.getStatus() != SpotStatus.Available) throw new ResponseStatusException(HttpStatus.CONFLICT, "This parking spot is not available");
        if (spot.getSpotType() == SpotType.Faculty && user.getRole() != Role.Faculty && user.getRole() != Role.Admin) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Faculty parking is reserved for faculty members");
        if (reservationRepository.existsBySpotIdAndStatus(spot.getId(), ReservationStatus.Active)) throw new ResponseStatusException(HttpStatus.CONFLICT, "This parking spot already has an active reservation");
        Reservation reservation = new Reservation();
        reservation.setUser(user); reservation.setSpot(spot); reservation.setStatus(ReservationStatus.Active);
        reservation = reservationRepository.saveAndFlush(reservation);

      spot.setStatus(SpotStatus.Occupied);
        spotRepository.save(spot);
        return new ReservationResponse(reservation.getId(), spot.getSpotNumber(), spot.getZoneName(), reservation.getReservationTime(), reservation.getStatus());
    }

    @Transactional
    public void cancel(String email, Long id) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Reservation r = reservationRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
        if (!r.getUser().getId().equals(user.getId()) && user.getRole() != Role.Admin) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot cancel another user's reservation");
        if (r.getStatus() != ReservationStatus.Active) throw new ResponseStatusException(HttpStatus.CONFLICT, "Only active reservations can be cancelled");
        r.setStatus(ReservationStatus.Cancelled); reservationRepository.save(r);

      ParkingSpot spot = r.getSpot();
        if (spot.getStatus() == SpotStatus.Occupied) {
            spot.setStatus(SpotStatus.Available);
            spotRepository.save(spot);
        }
    }
}
