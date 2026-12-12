package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.Role;
import com.smartcampus.parking.entity.SpotType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Input-validation unit tests (owner: Student 4).
 * They check the validation rules (@NotBlank, @Email, @Size, @NotNull) written on the DTOs,
 * without starting the application or the database.
 */
class DtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    /** Returns the names of the fields that broke a rule. */
    private Set<String> invalidFields(Object request) {
        Set<? extends ConstraintViolation<?>> violations = validator.validate(request);
        return violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    @Test
    void validRegisterRequestHasNoErrors() {
        var request = new RegisterRequest("Reem Ahmed", "400000001", "reem@university.edu.sa", "password123", Role.Student);
        assertTrue(invalidFields(request).isEmpty());
    }

    @Test
    void registerRequestRejectsEmptyAndWrongValues() {
        var request = new RegisterRequest("", "", "not-an-email", "123", null);
        Set<String> fields = invalidFields(request);

        assertTrue(fields.contains("fullName"));
        assertTrue(fields.contains("universityId"));
        assertTrue(fields.contains("email"));
        assertTrue(fields.contains("password"));
        assertTrue(fields.contains("role"));
    }

    @Test
    void passwordMustHaveAtLeastEightCharacters() {
        var shortPassword = new RegisterRequest("Reem", "400000001", "reem@university.edu.sa", "1234567", Role.Student);
        var okPassword = new RegisterRequest("Reem", "400000001", "reem@university.edu.sa", "12345678", Role.Student);

        assertTrue(invalidFields(shortPassword).contains("password"));
        assertFalse(invalidFields(okPassword).contains("password"));
    }

    @Test
    void loginRequestRequiresEmailAndPassword() {
        Set<String> fields = invalidFields(new LoginRequest("", ""));
        assertEquals(Set.of("email", "password"), fields);
    }

    @Test
    void reservationRequestRequiresSpotId() {
        assertTrue(invalidFields(new CreateReservationRequest(null)).contains("spotId"));
        assertTrue(invalidFields(new CreateReservationRequest(1L)).isEmpty());
    }

    @Test
    void statusUpdateRequestRequiresStatus() {
        assertTrue(invalidFields(new StatusUpdateRequest(null)).contains("status"));
    }

    @Test
    void createSpotRequestRequiresAllFields() {
        Set<String> fields = invalidFields(new CreateSpotRequest("", " ", null));
        assertEquals(Set.of("spotNumber", "zoneName", "spotType"), fields);
    }

    @Test
    void validCreateSpotRequestHasNoErrors() {
        assertTrue(invalidFields(new CreateSpotRequest("A-24", "Main Gate Lot", SpotType.Standard)).isEmpty());
    }
}
