package app.management.event.service;

import app.management.event.exception.AuthenticationException;
import app.management.event.model.User;
import app.management.event.model.UserRole;
import app.management.event.repository.UserRepository;
import app.management.event.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private User admin;
    private User superAdmin;
    private User participant;

    @BeforeEach
    void setUp() {
        admin = new User(1, "admin", PasswordUtil.hashPassword("password123"),
                UserRole.ADMIN, null);

        superAdmin = new User(2, "superadmin",
                PasswordUtil.hashPassword("password123"),
                UserRole.SUPER_ADMIN, null);

        participant = new User(3, "participant",
                PasswordUtil.hashPassword("password123"),
                UserRole.PARTICIPANT, 10L);
    }

    @Test
    void loginWithValidCredentials() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        User result = authenticationService.login("admin", "password123");

        assertEquals(admin, result);
        assertTrue(authenticationService.isAuthenticated());
        assertEquals(admin, authenticationService.getCurrentUser());
    }

    @Test
    void loginWithUnknownUsernameThrowsException() {
        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class,
                () -> authenticationService.login("unknown", "password123"));

        assertFalse(authenticationService.isAuthenticated());
    }

    @Test
    void loginWithIncorrectPasswordThrowsException() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        assertThrows(AuthenticationException.class,
                () -> authenticationService.login("admin", "wrongpassword"));

        assertFalse(authenticationService.isAuthenticated());
    }

    @Test
    void loginWithNullUsernameThrowsException() {
        assertThrows(RuntimeException.class,
                () -> authenticationService.login(null, "password123"));
    }

    @Test
    void loginWithEmptyPasswordThrowsException() {
        assertThrows(AuthenticationException.class,
                () -> authenticationService.login("admin", " "));

        verifyNoInteractions(userRepository);
    }

    @Test
    void logoutClearsCurrentUser() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        authenticationService.login("admin", "password123");
        authenticationService.logout();

        assertFalse(authenticationService.isAuthenticated());

        assertThrows(AuthenticationException.class,
                () -> authenticationService.getCurrentUser());
    }

    @Test
    void getCurrentUserWithoutLoginThrowsException() {
        assertThrows(AuthenticationException.class,
                () -> authenticationService.getCurrentUser());
    }

    @Test
    void requireAdminAllowsAdministrator() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        authenticationService.login("admin", "password123");

        assertDoesNotThrow(authenticationService::requireAdmin);
    }

    @Test
    void requireAdminAllowsSuperAdmin() {
        when(userRepository.findByUsername("superadmin"))
                .thenReturn(Optional.of(superAdmin));

        authenticationService.login("superadmin", "password123");

        assertDoesNotThrow(authenticationService::requireAdmin);
    }

    @Test
    void requireAdminRejectsParticipant() {
        when(userRepository.findByUsername("participant"))
                .thenReturn(Optional.of(participant));

        authenticationService.login("participant", "password123");

        assertThrows(AuthenticationException.class,
                () -> authenticationService.requireAdmin());
    }

    @Test
    void requireSuperAdminAllowsSuperAdmin() {
        when(userRepository.findByUsername("superadmin"))
                .thenReturn(Optional.of(superAdmin));

        authenticationService.login("superadmin", "password123");

        assertDoesNotThrow(authenticationService::requireSuperAdmin);
    }

    @Test
    void requireSuperAdminRejectsAdmin() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        authenticationService.login("admin", "password123");

        assertThrows(AuthenticationException.class,
                () -> authenticationService.requireSuperAdmin());
    }

    @Test
    void createAdminWithSuperAdminAccount() {
        when(userRepository.findByUsername("superadmin"))
                .thenReturn(Optional.of(superAdmin));
        when(userRepository.existsByUsername("newadmin")).thenReturn(false);
        when(userRepository.create(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        authenticationService.login("superadmin", "password123");

        User result = authenticationService.createAdmin("newadmin", "newpassword");

        assertEquals("newadmin", result.getUsername());
        assertEquals(UserRole.ADMIN, result.getRole());
        assertNull(result.getParticipantId());
        assertTrue(PasswordUtil.verifyPassword(
                "newpassword", result.getPasswordHash()));
    }

    @Test
    void createAdminWithoutSuperAdminAccessThrowsException() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        authenticationService.login("admin", "password123");

        assertThrows(AuthenticationException.class,
                () -> authenticationService.createAdmin("newadmin", "newpassword"));
    }

    @Test
    void createAdminWithShortPasswordThrowsException() {
        when(userRepository.findByUsername("superadmin"))
                .thenReturn(Optional.of(superAdmin));

        authenticationService.login("superadmin", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> authenticationService.createAdmin("newadmin", "short"));
    }

    @Test
    void createAdminWithExistingUsernameThrowsException() {
        when(userRepository.findByUsername("superadmin"))
                .thenReturn(Optional.of(superAdmin));
        when(userRepository.existsByUsername("admin2")).thenReturn(true);

        authenticationService.login("superadmin", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> authenticationService.createAdmin("admin2", "password123"));
    }

    @Test
    void createParticipantAccountSuccessfully() {
        when(userRepository.existsByUsername("newparticipant"))
                .thenReturn(false);
        when(userRepository.create(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = authenticationService.createParticipantAccount(
                "newparticipant", "password123", 20L);

        assertEquals("newparticipant", result.getUsername());
        assertEquals(UserRole.PARTICIPANT, result.getRole());
        assertEquals(20L, result.getParticipantId());
        assertTrue(PasswordUtil.verifyPassword(
                "password123", result.getPasswordHash()));
    }

    @Test
    void createParticipantAccountWithShortPasswordThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> authenticationService.createParticipantAccount(
                        "participant2", "short", 20L));
    }

    @Test
    void createParticipantAccountWithExistingUsernameThrowsException() {
        when(userRepository.existsByUsername("existing"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authenticationService.createParticipantAccount(
                        "existing", "password123", 20L));
    }
}
