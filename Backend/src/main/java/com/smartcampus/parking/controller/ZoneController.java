package com.smartcampus.parking.controller;

import com.smartcampus.parking.dto.*;
import com.smartcampus.parking.service.SpotService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class ZoneController {

    private final SpotService spotService;

    public ZoneController(SpotService spotService) {
        this.spotService = spotService;
    }

    /** F3: GET /api/zones */
    @GetMapping
    public List<ZoneSummary> zones() {
        return spotService.findZones();
    }

    /** F7: GET /api/zones/congestion?zone=Gate 1 - Faculty Lot */
    @GetMapping("/congestion")
    public CongestionResponse congestion(@RequestParam String zone) {
        return spotService.congestionOf(zone);
    }
}
