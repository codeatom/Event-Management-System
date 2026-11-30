package app.management.event.ui;

import app.management.event.service.AuthenticationService;

/**
 * Controls application-wide operations such as shutdown.
 */
public class ApplicationController {

    private final AuthenticationService authenticationService;
    private boolean running = true;

    public ApplicationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    public void exit() {
        authenticationService.requireAdmin();
        running = false;

        System.out.println("\nThank you for using Event Management System.");
    }

    public boolean isRunning() {
        return running;
    }
}