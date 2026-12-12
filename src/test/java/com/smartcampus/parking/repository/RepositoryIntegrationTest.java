package com.smartcampus.parking.repository;

import com.smartcampus.parking.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Repository layer (owner: Student 1).
 * They use the real MySQL database. @Transactional undoes every change after each test,
 * so the database stays exactly as it was.
 */
@SpringBootTest
@Transactional
class RepositoryIntegrationTest {

    @Autowired private UserRepository userRepository;
    @Autowired private ParkingSpotRepository spotRepository;
    @Autowired private ReservationRepository reservationRepository;

    private User newUser(String email, String universityId, Role role) {
        User u = new User();
        u.setFullName("Test User");
        u.setUniversityId(universityId);
        u.setEmail(email);
        u.setPasswordHash("test-hash");
        u.setRole(role);
        return userRepository.save(u);
    }

    private ParkingSpot newSpot(String number, SpotStatus status, SpotType type) {
        ParkingSpot s = new ParkingSpot();
        s.setSpotNumber(number);
        s.setZoneName("Test Zone");
        s.setStatus(status);
        s.setSpotType(type);
        return spotRepository.save(s);
    }

    @Test
    void savedUserCanBeFoundByEmail() {
        newUser("repo.test@test.local", "TEST-U1", Role.Student);

        User found = userRepository.findByEmail("repo.test@test.local").orElseThrow();
        assertEquals("Test User", found.getFullName());
        assertEquals(Role.Student, found.getRole());
        assertNotNull(found.getId());
    }

    @Test
    void existsByEmailAndUniversityIdWork() {
        newUser("repo.exists@test.local", "TEST-U2", Role.Faculty);

        assertTrue(userRepository.existsByEmail("repo.exists@test.local"));
        assertTrue(userRepository.existsByUniversityId("TEST-U2"));
        assertFalse(userRepository.existsByEmail("nobody@test.local"));
    }

    @Test
    void existsBySpotNumberWorks() {
        newSpot("TEST-S1", SpotStatus.Available, SpotType.Standard);

        assertTrue(spotRepository.existsBySpotNumber("TEST-S1"));
        assertFalse(spotRepository.existsBySpotNumber("NO-SUCH-SPOT"));
    }

    @Test
    void reservationIsLinkedToItsUserAndSpot() {
        User user = newUser("repo.res@test.local", "TEST-U3", Role.Student);
        ParkingSpot spot = newSpot("TEST-S2", SpotStatus.Available, SpotType.Standard);

        Reservation r = new Reservation();
        r.setUser(user);
        r.setSpot(spot);
        r.setStatus(ReservationStatus.Active);
        reservationRepository.saveAndFlush(r);

        assertEquals(1, reservationRepository.findByUserId(user.getId()).size());
        assertTrue(reservationRepository.existsBySpotIdAndStatus(spot.getId(), ReservationStatus.Active));
        assertFalse(reservationRepository.existsBySpotIdAndStatus(spot.getId(), ReservationStatus.Cancelled));
    }
}
