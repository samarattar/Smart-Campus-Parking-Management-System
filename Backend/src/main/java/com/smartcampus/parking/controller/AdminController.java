package com.smartcampus.parking.controller;

import com.smartcampus.parking.dto.DashboardResponse;
import com.smartcampus.parking.service.SpotService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final SpotService spotService;

    public AdminController(SpotService spotService) {
        this.spotService = spotService;
    }

    /** F5: GET /api/admin/dashboard  (Admin only) */
    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return spotService.dashboard();
    }
}
