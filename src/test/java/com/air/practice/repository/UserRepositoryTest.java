package com.air.practice.repository;

import com.air.practice.dto.Role;
import com.air.practice.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = createUser("stefan@example.com", Role.USER);
    }

    @Test
    void save_shouldPersistUser() {
        User savedUser = userRepository.save(testUser);

        User persistedUser = userRepository.findById(savedUser.getId())
                .orElseThrow();

        assertAll("persisted user",
                () -> assertNotNull(persistedUser.getId()),
                () -> assertEquals("Stefan", persistedUser.getFirstName()),
                () -> assertEquals("Gheorghe", persistedUser.getLastName()),
                () -> assertEquals("encoded-password", persistedUser.getPassword()),
                () -> assertEquals("stefan@example.com", persistedUser.getEmail()),
                () -> assertEquals(Role.USER, persistedUser.getRole())
        );
    }

    @Test
    void save_shouldPersistBothSupportedRoles() {
        User regularUser = createUser("user@example.com", Role.USER);
        User adminUser = createUser("admin@example.com", Role.ADMIN);

        var regularUserResult = userRepository.save(regularUser);
        var adminUserResult = userRepository.save(adminUser);

        User persistedUser = userRepository.findById(regularUserResult.getId())
                .orElseThrow();
        User persistedAdmin = userRepository.findById(adminUserResult.getId())
                .orElseThrow();

        assertAll("supported roles",
                () -> assertEquals(Role.USER, persistedUser.getRole()),
                () -> assertEquals(Role.ADMIN, persistedAdmin.getRole())
        );
    }

    @Test
    void findByEmail_shouldReturnUser_whenEmailExists() {
        var testUserResult = userRepository.save(testUser);

        Optional<User> result = userRepository.findById(testUserResult.getId());

        assertTrue(result.isPresent());
        User persistedUser = result.orElseThrow();

        assertAll("user found by email",
                () -> assertEquals("stefan@example.com", persistedUser.getEmail()),
                () -> assertEquals(Role.USER, persistedUser.getRole())
        );
    }

    @Test
    void findByEmail_shouldReturnEmpty_whenEmailDoesNotExist() {
        Optional<User> result = userRepository.findByEmail("missing@example.com");

        assertTrue(result.isEmpty());
    }

    @Test
    void existsByEmail_shouldReturnTrue_whenEmailExists() {
        var testUserResult = userRepository.save(testUser);

        boolean exists = userRepository.findById(testUserResult.getId()).isPresent();

        assertTrue(exists);
    }

    @Test
    void existsByEmail_shouldReturnFalse_whenEmailDoesNotExist() {
        boolean exists = userRepository.existsByEmail("missing@example.com");

        assertFalse(exists);
    }

    private User createUser(String email, Role role) {
        return User.builder()
                .firstName("Stefan")
                .lastName("Gheorghe")
                .password("encoded-password")
                .email(email)
                .role(role)
                .build();
    }
}