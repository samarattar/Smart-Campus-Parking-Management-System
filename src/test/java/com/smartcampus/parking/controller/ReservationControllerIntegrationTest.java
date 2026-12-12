package com.smartcampus.parking.controller;

import com.smartcampus.parking.entity.*;
import com.smartcampus.parking.repository.ParkingSpotRepository;
import com.smartcampus.parking.repository.ReservationRepository;
import com.smartcampus.parking.repository.UserRepository;
import com.smartcampus.parking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservationControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private ParkingSpotRepository spotRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private JwtService jwtService;

    private String userToken(String email, Role role) {
        User u = new User();
        u.setFullName("Reservation Test");
        u.setUniversityId("TEST-" + email.hashCode());
        u.setEmail(email);
        u.setPasswordHash("test-hash");
        u.setRole(role);
        userRepository.save(u);
        return "Bearer " + jwtService.generateToken(email, role);
    }

    private ParkingSpot newSpot(String number, SpotStatus status, SpotType type) {
        ParkingSpot s = new ParkingSpot();
        s.setSpotNumber(number);
        s.setZoneName("Test Zone");
        s.setStatus(status);
        s.setSpotType(type);
        return spotRepository.save(s);
    }

    private String body(Long spotId) {
        return "{\"spotId\":" + spotId + "}";
    }

    @Test
    void studentCanReserveAvailableSpot() throws Exception {
        String token = userToken("res.student1@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R1", SpotStatus.Available, SpotType.Standard);

        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body(spot.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.spotNumber").value("TEST-R1"))
                .andExpect(jsonPath("$.status").value("Active"));
    }

    @Test
    void reservingOccupiedSpotReturns409() throws Exception {
        String token = userToken("res.student2@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R2", SpotStatus.Occupied, SpotType.Standard);

        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body(spot.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("This parking spot is not available"));
    }

    @Test
    void studentCannotReserveFacultySpot() throws Exception {
        String token = userToken("res.student3@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R3", SpotStatus.Available, SpotType.Faculty);

        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body(spot.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Faculty parking is reserved for faculty members"));
    }

    @Test
    void facultyCanReserveFacultySpot() throws Exception {
        String token = userToken("res.faculty1@test.local", Role.Faculty);
        ParkingSpot spot = newSpot("TEST-R4", SpotStatus.Available, SpotType.Faculty);

        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body(spot.getId())))
                .andExpect(status().isCreated());
    }

    @Test
    void reservationWithoutSpotIdReturns400() throws Exception {
        String token = userToken("res.student4@test.local", Role.Student);

        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.spotId").exists());
    }

    @Test
    void reservingUnknownSpotReturns404() throws Exception {
        String token = userToken("res.student5@test.local", Role.Student);

        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body(999999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    void ownerCanCancelActiveReservationOnlyOnce() throws Exception {
        String token = userToken("res.student6@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R5", SpotStatus.Available, SpotType.Standard);
        Reservation r = new Reservation();
        r.setUser(userRepository.findByEmail("res.student6@test.local").orElseThrow());
        r.setSpot(spot);
        r.setStatus(ReservationStatus.Active);
        Long id = reservationRepository.save(r).getId();

        mockMvc.perform(patch("/api/reservations/" + id + "/cancel").header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/api/reservations/" + id + "/cancel").header("Authorization", token))
                .andExpect(status().isConflict());
    }

    @Test
    void userCannotCancelAnotherUsersReservation() throws Exception {
        userToken("res.owner@test.local", Role.Student);
        String otherToken = userToken("res.other@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R6", SpotStatus.Available, SpotType.Standard);
        Reservation r = new Reservation();
        r.setUser(userRepository.findByEmail("res.owner@test.local").orElseThrow());
        r.setSpot(spot);
        r.setStatus(ReservationStatus.Active);
        Long id = reservationRepository.save(r).getId();

        mockMvc.perform(patch("/api/reservations/" + id + "/cancel").header("Authorization", otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void reservingSpotMakesItOccupiedAndCancellingMakesItAvailable() throws Exception {
        String token = userToken("res.student8@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R8", SpotStatus.Available, SpotType.Standard);

        String response = mockMvc.perform(post("/api/reservations").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body(spot.getId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        assertEquals(SpotStatus.Occupied, spotRepository.findById(spot.getId()).orElseThrow().getStatus());

        String id = response.replaceAll(".*\"reservationId\":(\\d+).*", "$1");
        mockMvc.perform(patch("/api/reservations/" + id + "/cancel").header("Authorization", token))
                .andExpect(status().isNoContent());
        assertEquals(SpotStatus.Available, spotRepository.findById(spot.getId()).orElseThrow().getStatus());
    }

    @Test
    void myReservationsShowsOnlyMyReservations() throws Exception {
        String token = userToken("res.student7@test.local", Role.Student);
        ParkingSpot spot = newSpot("TEST-R7", SpotStatus.Available, SpotType.Standard);
        mockMvc.perform(post("/api/reservations").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(body(spot.getId())));

        mockMvc.perform(get("/api/reservations/my").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].spotNumber").value("TEST-R7"));
    }
}
