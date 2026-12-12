package com.smartcampus.parking.controller;

import com.smartcampus.parking.dto.*;
import com.smartcampus.parking.entity.*;
import com.smartcampus.parking.service.SpotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/spots")
public class SpotController {

    private final SpotService spotService;

    public SpotController(SpotService spotService) {
        this.spotService = spotService;
    }

    /** F2 and F4: GET /api/spots?zone=&status=&type= */
    @GetMapping
    public List<SpotResponse> list(@RequestParam(required = false) String zone,
                                   @RequestParam(required = false) SpotStatus status,
                                   @RequestParam(required = false) SpotType type,
                                   Authentication auth) {
        // F4: faculty spots are visible to Faculty only
        if (type == SpotType.Faculty && !hasRole(auth, "ROLE_FACULTY") && !hasRole(auth, "ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Faculty parking information is for faculty only");
        }
        return spotService.findSpots(zone, status, type)
                .stream()
                .filter(spot -> hasRole(auth, "ROLE_FACULTY") || hasRole(auth, "ROLE_ADMIN")
                        || spot.type() != SpotType.Faculty)
                .toList();    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpotResponse create(@Valid @RequestBody CreateSpotRequest request) {
        return spotService.createSpot(request);
    }

    /** F6: PATCH /api/spots/{id}/status  (Admin only, enforced in SecurityConfig) */
    @PatchMapping("/{id}/status")
    public SpotResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return spotService.updateStatus(id, request.status());
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
    }
}
