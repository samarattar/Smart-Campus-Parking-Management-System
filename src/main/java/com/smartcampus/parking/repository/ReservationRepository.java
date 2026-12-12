package com.smartcampus.parking.repository;

import com.smartcampus.parking.entity.Reservation;
import com.smartcampus.parking.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    boolean existsBySpotIdAndStatus(Long spotId, ReservationStatus status);
}
