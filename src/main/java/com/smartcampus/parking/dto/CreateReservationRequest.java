package com.smartcampus.parking.dto;

import jakarta.validation.constraints.NotNull;

public record CreateReservationRequest(@NotNull Long spotId) { }
