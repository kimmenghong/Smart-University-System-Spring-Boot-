package com.sums.university;

import com.sums.university.dto.auth.CreateUserForm;
import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserAccountService userAccountService;

    @BeforeEach
    void setUp() {
        userAccountService = new UserAccountService(
                userRepository,
                roleRepository,
                studentRepository,
                auditLogRepository,
                passwordEncoder
        );
    }

    @Test
    @DisplayName("1. createUser creates a user with specified role and hashed password")
    void testCreateUserSuccess() {
        CreateUserForm form = new CreateUserForm();
        form.setUsername("newlecturer");
        form.setEmail("lecturer@sums.edu.kh");
        form.setDisplayName("Dr. New Lecturer");
        form.setPassword("TempPass123!");
        form.setRoleName("ROLE_LECTURER");

        Role role = new Role("ROLE_LECTURER", "Lecturer Role");
        when(userRepository.existsByUsername("newlecturer")).thenReturn(false);
        when(userRepository.existsByEmail("lecturer@sums.edu.kh")).thenReturn(false);
        when(roleRepository.findByName("ROLE_LECTURER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("TempPass123!")).thenReturn("$2a$10$hashed");

        User saved = new User();
        saved.setId(8L);
        saved.setUsername("newlecturer");
        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = userAccountService.createUser(form, "admin");

        assertNotNull(result);
        assertEquals("newlecturer", result.getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("2. toggleUserEnabled prevents admin from disabling their own account (self-protection)")
    void testToggleUserEnabledSelfProtection() {
        Long adminId = 1L;

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                userAccountService.toggleUserEnabled(adminId, adminId, "admin"));

        assertTrue(ex.getMessage().contains("cannot disable your own active administrator account"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("3. toggleUserLocked prevents admin from locking their own account (self-protection)")
    void testToggleUserLockedSelfProtection() {
        Long adminId = 1L;

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                userAccountService.toggleUserLocked(adminId, adminId, "admin"));

        assertTrue(ex.getMessage().contains("cannot lock your own active administrator account"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("4. toggleUserEnabled toggles status for another user")
    void testToggleUserEnabledSuccess() {
        User targetUser = new User();
        targetUser.setId(2L);
        targetUser.setUsername("target");
        targetUser.setEnabled(true);

        when(userRepository.findById(2L)).thenReturn(Optional.of(targetUser));

        userAccountService.toggleUserEnabled(2L, 1L, "admin");

        assertFalse(targetUser.isEnabled());
        verify(userRepository).save(targetUser);
    }

    @Test
    @DisplayName("5. changePassword verifies current password and updates hash")
    void testChangePasswordSuccess() {
        User user = new User();
        user.setId(3L);
        user.setPasswordHash("$2a$10$existingHash");

        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("OldPassword123!", "$2a$10$existingHash")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("$2a$10$newHash");

        userAccountService.changePassword(3L, "OldPassword123!", "NewPassword123!", "NewPassword123!");

        assertEquals("$2a$10$newHash", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("6. changePassword rejects incorrect current password")
    void testChangePasswordIncorrectCurrentPassword() {
        User user = new User();
        user.setId(3L);
        user.setPasswordHash("$2a$10$existingHash");

        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword!", "$2a$10$existingHash")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                userAccountService.changePassword(3L, "WrongPassword!", "NewPassword123!", "NewPassword123!"));

        assertTrue(ex.getMessage().contains("Current password does not match"));
        verify(userRepository, never()).save(any());
    }
}
