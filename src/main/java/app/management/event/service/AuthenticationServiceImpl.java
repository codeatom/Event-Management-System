package app.management.event.service;

import app.management.event.exception.AuthenticationException;
import app.management.event.model.User;
import app.management.event.model.UserRole;
import app.management.event.repository.UserRepository;
import app.management.event.util.InputValidator;
import app.management.event.util.PasswordUtil;

/**
 * Handles login, logout and authorization.
 */
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private User currentUser;

    public AuthenticationServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String password) {

        InputValidator.requireText(username, "Username");

        if (password == null || password.isBlank()) {
            throw new AuthenticationException("Password cannot be empty.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }

        currentUser = user;

        return user;
    }

    @Override
    public void logout() {
        currentUser = null;
    }

    @Override
    public User getCurrentUser() {

        if (currentUser == null) {
            throw new AuthenticationException("You must log in first.");
        }

        return currentUser;
    }

    @Override
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    @Override
    public void requireAdmin() {

        if (!getCurrentUser().isAdmin()) {
            throw new AuthenticationException("Administrator access required.");
        }
    }

    @Override
    public void requireSuperAdmin() {

        if (!getCurrentUser().isSuperAdmin()) {
            throw new AuthenticationException("Super administrator access required.");
        }
    }

    @Override
    public User createAdmin(String username, String password) {

        requireSuperAdmin();

        InputValidator.requireText(username, "Username");

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already registered.");
        }

        User admin = new User(
                0,
                username,
                PasswordUtil.hashPassword(password),
                UserRole.ADMIN,
                null
        );

        return userRepository.create(admin);
    }

    @Override
    public User createParticipantAccount(
            String username, String password, long participantId) {

        InputValidator.requireText(username, "Username");

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username is already registered."
            );
        }

        User participant = new User(
                0,
                username,
                PasswordUtil.hashPassword(password),
                UserRole.PARTICIPANT,
                participantId
        );

        return userRepository.create(participant);
    }
}