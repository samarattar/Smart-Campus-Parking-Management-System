package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.Role;

public record AuthResponse(String token, String fullName, Role role) {
}
