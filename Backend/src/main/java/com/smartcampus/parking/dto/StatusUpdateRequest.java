package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.SpotStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull(message = "Status is required") SpotStatus status) {
}
