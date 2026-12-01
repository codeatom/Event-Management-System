package app.management.event.service;

import app.management.event.model.User;

public interface AuthenticationService {

    User login(String username, String password);

    void logout();

    User getCurrentUser();

    boolean isAuthenticated();

    void requireAdmin();

    void requireSuperAdmin();

    User createAdmin(String username, String password);

    User createParticipantAccount(String username, String password, long participantId);
}