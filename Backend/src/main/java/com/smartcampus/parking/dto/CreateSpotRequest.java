package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.SpotType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSpotRequest(@NotBlank String spotNumber, @NotBlank String zoneName,
                                @NotNull SpotType spotType) { }
