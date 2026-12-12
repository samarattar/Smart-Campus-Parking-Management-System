package com.smartcampus.parking.dto;

import java.util.List;

public record DashboardResponse(long totalSpots, long available, long occupied, long maintenance,
                                List<CongestionResponse> zones) {
}
