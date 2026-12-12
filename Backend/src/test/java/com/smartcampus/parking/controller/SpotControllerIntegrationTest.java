package com.smartcampus.parking.controller;

import com.smartcampus.parking.entity.*;
import com.smartcampus.parking.repository.ParkingSpotRepository;
import com.smartcampus.parking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for spots, zones and the admin features (owner: Student 5).
 * Each test creates its own spots, and @Transactional removes them after the test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SpotControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ParkingSpotRepository spotRepository;
    @Autowired private JwtService jwtService;

    private String bearer(Role role) {
        return "Bearer " + jwtService.generateToken("spot.test." + role.name() + "@test.local", role);
    }

    private ParkingSpot newSpot(String number, SpotStatus status, SpotType type) {
        ParkingSpot s = new ParkingSpot();
        s.setSpotNumber(number);
        s.setZoneName("Test Zone");
        s.setStatus(status);
        s.setSpotType(type);
        return spotRepository.save(s);
    }

    // ---------- F2 / F4: viewing spots ----------

    @Test
    void studentDoesNotSeeFacultySpots() throws Exception {
        newSpot("TEST-F1", SpotStatus.Available, SpotType.Faculty);

        mockMvc.perform(get("/api/spots").header("Authorization", bearer(Role.Student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.type == 'Faculty')]").isEmpty());
    }

    @Test
    void studentAskingForFacultySpotsIsForbidden() throws Exception {
        mockMvc.perform(get("/api/spots").param("type", "Faculty").header("Authorization", bearer(Role.Student)))
                .andExpect(status().isForbidden());
    }

    @Test
    void facultyCanSeeFacultySpots() throws Exception {
        newSpot("TEST-F2", SpotStatus.Available, SpotType.Faculty);

        mockMvc.perform(get("/api/spots").param("type", "Faculty").header("Authorization", bearer(Role.Faculty)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.spotNumber == 'TEST-F2')]").isNotEmpty());
    }

    @Test
    void invalidStatusFilterReturns400() throws Exception {
        mockMvc.perform(get("/api/spots").param("status", "Broken").header("Authorization", bearer(Role.Student)))
                .andExpect(status().isBadRequest());
    }

    // ---------- F3 / F7: zones and congestion ----------

    @Test
    void congestionOfZoneIsCalculated() throws Exception {
        newSpot("TEST-Z1", SpotStatus.Occupied, SpotType.Standard);
        newSpot("TEST-Z2", SpotStatus.Available, SpotType.Standard);

        mockMvc.perform(get("/api/zones/congestion").param("zone", "Test Zone").header("Authorization", bearer(Role.Student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpots").value(2))
                .andExpect(jsonPath("$.occupancyPercent").value(50))
                .andExpect(jsonPath("$.congestionLevel").value("MEDIUM"));
    }

    @Test
    void unknownZoneReturns404() throws Exception {
        mockMvc.perform(get("/api/zones/congestion").param("zone", "No Such Zone").header("Authorization", bearer(Role.Student)))
                .andExpect(status().isNotFound());
    }

    // ---------- F6: admin updates status / adds a spot ----------

    @Test
    void adminCanUpdateSpotStatus() throws Exception {
        ParkingSpot spot = newSpot("TEST-A1", SpotStatus.Available, SpotType.Standard);

        mockMvc.perform(patch("/api/spots/" + spot.getId() + "/status").header("Authorization", bearer(Role.Admin))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"Maintenance\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Maintenance"));
    }

    @Test
    void studentCannotUpdateSpotStatus() throws Exception {
        ParkingSpot spot = newSpot("TEST-A2", SpotStatus.Available, SpotType.Standard);

        mockMvc.perform(patch("/api/spots/" + spot.getId() + "/status").header("Authorization", bearer(Role.Student))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"Occupied\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidStatusValueReturns400() throws Exception {
        ParkingSpot spot = newSpot("TEST-A3", SpotStatus.Available, SpotType.Standard);

        mockMvc.perform(patch("/api/spots/" + spot.getId() + "/status").header("Authorization", bearer(Role.Admin))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"Broken\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addingSpotWithMissingFieldsReturns400() throws Exception {
        mockMvc.perform(post("/api/spots").header("Authorization", bearer(Role.Admin))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"spotNumber\":\"\",\"zoneName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.spotNumber").exists());
    }

    @Test
    void addingDuplicateSpotNumberReturns409() throws Exception {
        newSpot("TEST-D1", SpotStatus.Available, SpotType.Standard);

        mockMvc.perform(post("/api/spots").header("Authorization", bearer(Role.Admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"spotNumber\":\"TEST-D1\",\"zoneName\":\"Test Zone\",\"spotType\":\"Standard\"}"))
                .andExpect(status().isConflict());
    }
}
