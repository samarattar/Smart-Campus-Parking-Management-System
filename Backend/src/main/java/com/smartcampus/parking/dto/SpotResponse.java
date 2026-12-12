package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.*;

public record SpotResponse(Long id, String spotNumber, String zone, SpotStatus status, SpotType type) {
    public static SpotResponse from(ParkingSpot s) {
        return new SpotResponse(s.getId(), s.getSpotNumber(), s.getZoneName(), s.getStatus(), s.getSpotType());
    }
}
