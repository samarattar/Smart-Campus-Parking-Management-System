package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponse(Long reservationId, String spotNumber, String zone,
                                  LocalDateTime reservationTime, ReservationStatus status) {
}
