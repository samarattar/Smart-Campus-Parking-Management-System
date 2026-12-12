package com.smartcampus.parking.dto;

public record CongestionResponse(String zone, long totalSpots, long occupiedSpots,
                                 int occupancyPercent, String congestionLevel) {
}
