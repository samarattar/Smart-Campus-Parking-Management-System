package com.smartcampus.parking.repository;

import com.smartcampus.parking.entity.ParkingSpot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {
    boolean existsBySpotNumber(String spotNumber);
}
