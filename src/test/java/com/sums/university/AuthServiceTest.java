package com.sums.university;

import com.sums.university.dto.auth.RegistrationForm;
import com.sums.university.entity.AccountActivationToken;
import com.sums.university.entity.PasswordResetToken;
import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.*;
import com.sums.university.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock
    private AccountActivationTokenRepository activationTokenRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                roleRepository,
                studentRepository,
                passwordResetTokenRepository,
                activationTokenRepository,
                auditLogRepository,
                passwordEncoder
        );
    }

    @Test
    @DisplayName("1. registerStudent creates pending student user and returns raw activation token")
    void testRegisterStudentSuccess() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("newstudent");
        form.setEmail("newstudent@sums.edu.kh");
        form.setDisplayName("New Student");
        form.setPassword("SecretPass123!");
        form.setConfirmPassword("SecretPass123!");

        Role studentRole = new Role("ROLE_STUDENT", "Student Role");
        when(userRepository.existsByUsername("newstudent")).thenReturn(false);
        when(userRepository.existsByEmail("newstudent@sums.edu.kh")).thenReturn(false);
        when(roleRepository.findByName("ROLE_STUDENT")).thenReturn(Optional.of(studentRole));
        when(passwordEncoder.encode("SecretPass123!")).thenReturn("$2a$10$hashedPassword");

        User savedUser = new User();
        savedUser.setId(10L);
        savedUser.setUsername("newstudent");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        String rawToken = authService.registerStudent(form);

        assertNotNull(rawToken);
        assertEquals(36, rawToken.length()); // Standard UUID string length
        verify(activationTokenRepository).save(any(AccountActivationToken.class));
        verify(auditLogRepository).save(any());
    }

    @Test
    @DisplayName("2. registerStudent rejects when passwords do not match")
    void testRegisterStudentPasswordMismatch() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("mismatch");
        form.setPassword("Pass123!");
        form.setConfirmPassword("Different123!");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.registerStudent(form));
        assertEquals("Passwords do not match", ex.getMessage());
    }

    @Test
    @DisplayName("3. registerStudent rejects duplicate username")
    void testRegisterStudentDuplicateUsername() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("existinguser");
        form.setPassword("Pass123!");
        form.setConfirmPassword("Pass123!");

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.registerStudent(form));
        assertTrue(ex.getMessage().contains("already taken"));
    }

    @Test
    @DisplayName("4. activateAccount succeeds with valid unexpired token")
    void testActivateAccountSuccess() {
        String rawToken = "valid-token-uuid-12345";
        String hashedToken = AuthService.hashToken(rawToken);

        User pendingUser = new User();
        pendingUser.setId(5L);
        pendingUser.setEnabled(false);

        AccountActivationToken token = new AccountActivationToken(
                pendingUser,
                hashedToken,
                LocalDateTime.now().plusHours(2)
        );

        when(activationTokenRepository.findByTokenHash(hashedToken)).thenReturn(Optional.of(token));

        boolean result = authService.activateAccount(rawToken);

        assertTrue(result);
        assertTrue(pendingUser.isEnabled());
        assertNotNull(token.getUsedAt());
        verify(userRepository).save(pendingUser);
    }

    @Test
    @DisplayName("5. activateAccount fails with invalid or expired token")
    void testActivateAccountExpired() {
        String rawToken = "expired-token";
        String hashedToken = AuthService.hashToken(rawToken);

        User user = new User();
        user.setEnabled(false);
        AccountActivationToken expiredToken = new AccountActivationToken(
                user,
                hashedToken,
                LocalDateTime.now().minusHours(1)
        );

        when(activationTokenRepository.findByTokenHash(hashedToken)).thenReturn(Optional.of(expiredToken));

        boolean result = authService.activateAccount(rawToken);

        assertFalse(result);
        assertFalse(user.isEnabled());
        assertNull(expiredToken.getUsedAt());
    }

    @Test
    @DisplayName("6. createPasswordResetRequest returns empty when user is not found (anti-enumeration)")
    void testCreatePasswordResetNonExistentUser() {
        when(userRepository.findByUsernameOrEmail("ghost@example.com")).thenReturn(Optional.empty());

        Optional<String> tokenOpt = authService.createPasswordResetRequest("ghost@example.com");

        assertTrue(tokenOpt.isEmpty());
        verify(passwordResetTokenRepository, never()).save(any());
    }

    @Test
    @DisplayName("7. createPasswordResetRequest creates token and returns raw token for existing user")
    void testCreatePasswordResetSuccess() {
        User user = new User();
        user.setId(1L);
        user.setUsername("menghong");

        when(userRepository.findByUsernameOrEmail("menghong")).thenReturn(Optional.of(user));

        Optional<String> tokenOpt = authService.createPasswordResetRequest("menghong");

        assertTrue(tokenOpt.isPresent());
        assertEquals(36, tokenOpt.get().length());
        verify(passwordResetTokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    @DisplayName("8. resetPassword updates user password hash and invalidates token")
    void testResetPasswordSuccess() {
        String rawToken = "my-reset-token";
        String hashedToken = AuthService.hashToken(rawToken);

        User user = new User();
        user.setPasswordHash("oldHash");

        PasswordResetToken token = new PasswordResetToken(
                user,
                hashedToken,
                LocalDateTime.now().plusMinutes(20)
        );

        when(passwordResetTokenRepository.findByTokenHash(hashedToken)).thenReturn(Optional.of(token));
        when(passwordEncoder.encode("NewSecret2026!")).thenReturn("$2a$10$newHashedPassword");

        boolean success = authService.resetPassword(rawToken, "NewSecret2026!", "NewSecret2026!");

        assertTrue(success);
        assertEquals("$2a$10$newHashedPassword", user.getPasswordHash());
        assertNotNull(token.getUsedAt());
        verify(userRepository).save(user);
    }
}
