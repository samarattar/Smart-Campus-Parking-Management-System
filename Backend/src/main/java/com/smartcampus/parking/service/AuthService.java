package com.smartcampus.parking.service;

import com.smartcampus.parking.dto.*;
import com.smartcampus.parking.entity.Role;
import com.smartcampus.parking.entity.User;
import com.smartcampus.parking.repository.UserRepository;
import com.smartcampus.parking.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest req) {
        // Nobody can create an Admin account through the public API
        if (req.role() == Role.Admin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin accounts cannot be self-registered");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        if (userRepository.existsByUniversityId(req.universityId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "University ID is already registered");
        }
        User user = new User();
        user.setFullName(req.fullName());
        user.setUniversityId(req.universityId());
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));   // never store the plain password
        user.setRole(req.role());
        userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user.getEmail(), user.getRole()), user.getFullName(), user.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                // same message for wrong email or wrong password, so attackers learn nothing
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(jwtService.generateToken(user.getEmail(), user.getRole()), user.getFullName(), user.getRole());
    }
}
