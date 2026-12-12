package com.smartcampus.parking.controller;

import com.smartcampus.parking.entity.Role;
import com.smartcampus.parking.entity.User;
import com.smartcampus.parking.repository.UserRepository;
import com.smartcampus.parking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for authentication, authorization and input validation (owner: Student 3).
 * MockMvc sends real requests through the security filter, controllers, services and MySQL.
 * @Transactional undoes every change after each test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private void createUser(String email, String password, Role role) {
        User u = new User();
        u.setFullName("Auth Test");
        u.setUniversityId("TEST-" + email.hashCode());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setRole(role);
        userRepository.save(u);
    }

    private String json(String fullName, String universityId, String email, String password, String role) {
        return "{\"fullName\":\"" + fullName + "\",\"universityId\":\"" + universityId + "\",\"email\":\"" + email
                + "\",\"password\":\"" + password + "\",\"role\":\"" + role + "\"}";
    }

    // ---------- Registration (input validation) ----------

    @Test
    void registerWithValidDataReturns201AndToken() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("New Student", "TEST-R1", "new.student@test.local", "password123", "Student")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("Student"));
    }

    @Test
    void registerWithInvalidDataReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "TEST-R2", "not-an-email", "123", "Student")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fields.fullName").exists())
                .andExpect(jsonPath("$.fields.email").value("Email format is invalid"))
                .andExpect(jsonPath("$.fields.password").value("Password must be at least 8 characters"));
    }

    @Test
    void registerAsAdminIsForbidden() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Fake Admin", "TEST-R3", "fake.admin@test.local", "password123", "Admin")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Admin accounts cannot be self-registered"));
    }

    @Test
    void registerWithExistingEmailReturns409() throws Exception {
        createUser("taken@test.local", "password123", Role.Student);

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Someone", "TEST-R4", "taken@test.local", "password123", "Student")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email is already registered"));
    }

    // ---------- Login ----------

    @Test
    void loginWithCorrectPasswordReturnsToken() throws Exception {
        createUser("login.ok@test.local", "password123", Role.Student);

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"login.ok@test.local\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        createUser("login.bad@test.local", "password123", Role.Student);

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"login.bad@test.local\",\"password\":\"WrongPassword\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid email or password"));
    }

    @Test
    void loginWithEmptyFieldsReturns400() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.email").value("Email is required"));
    }

    // ---------- Authorization (JWT + roles) ----------

    @Test
    void requestWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/spots"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithInvalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/spots").header("Authorization", "Bearer this.is.not.a.valid.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCannotOpenAdminDashboard() throws Exception {
        String token = jwtService.generateToken("any.student@test.local", Role.Student);

        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenAdminDashboard() throws Exception {
        String token = jwtService.generateToken("any.admin@test.local", Role.Admin);

        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpots").exists());
    }
}
