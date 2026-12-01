package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.model.Individual;
import app.management.event.model.Organization;
import app.management.event.model.Participant;
import app.management.event.model.User;
import app.management.event.service.AuthenticationService;
import app.management.event.service.EventService;
import app.management.event.service.ParticipantService;

import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner;
    private final ApplicationController applicationController;
    private final EventService eventService;
    private final ParticipantMenu participantMenu;
    private final AdminMenu adminMenu;
    private final SuperAdminMenu superAdminMenu;
    private final AuthenticationService authenticationService;
    private final ParticipantService participantService;

    public ConsoleMenu(
            Scanner scanner,
            ApplicationController applicationController,
            EventService eventService,
            ParticipantMenu participantMenu,
            AdminMenu adminMenu,
            SuperAdminMenu superAdminMenu,
            AuthenticationService authenticationService,
            ParticipantService participantService) {

        this.scanner = scanner;
        this.applicationController = applicationController;
        this.eventService = eventService;
        this.participantMenu = participantMenu;
        this.adminMenu = adminMenu;
        this.superAdminMenu = superAdminMenu;
        this.authenticationService = authenticationService;
        this.participantService = participantService;
    }

    public void start() {

        while (applicationController.isRunning()) {

            System.out.println("\n========================================");
            System.out.println("       EVENT MANAGEMENT SYSTEM");
            System.out.println("========================================");
            System.out.println("1. View Upcoming Events");
            System.out.println("2. Recently Concluded Events");
            System.out.println("3. Login");
            System.out.println("4. Create Account");
            System.out.println("========================================");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1" -> viewUpcomingEvents();

                    case "2" -> viewRecentlyConcludedEvents();

                    case "3" -> login();

                    case "4" -> registerParticipantAccount();

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                ExceptionHandler.handle(e);
            }
        }
    }

    private void viewUpcomingEvents() {

        System.out.println("\n========== UPCOMING EVENTS ==========");

        var events = eventService.getUpcomingEvents();

        if (events.isEmpty()) {
            System.out.println("No upcoming events available.");
            return;
        }

        events.forEach(System.out::println);
    }

    private void viewRecentlyConcludedEvents() {

        System.out.println("\n====== RECENTLY CONCLUDED EVENTS ======");

        var events = eventService.getRecentlyConcludedEvents();

        if (events.isEmpty()) {
            System.out.println("No recently concluded events.");
            return;
        }

        events.forEach(System.out::println);
    }

    private void login() {

        System.out.println("\n========== LOGIN ==========");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authenticationService.login(username, password);

        System.out.println("\nWelcome, " + user.getUsername() + "!");

        navigateByRole(user);
    }

    /**
     * Opens the appropriate menu based on the user's role.
     */
    private void navigateByRole(User user) {

        try {

            switch (user.getRole()) {

                case SUPER_ADMIN -> superAdminMenu.show();

                case ADMIN -> adminMenu.show();

                case PARTICIPANT -> participantMenu.show();
            }

        } finally {
            if (authenticationService.isAuthenticated()) {
                authenticationService.logout();
            }

            System.out.println("\nYou have been logged out.");
        }
    }

    private void registerParticipantAccount() {

        System.out.println("\n========== CREATE ACCOUNT ==========");

        System.out.println("1. Individual");
        System.out.println("2. Organization");

        System.out.print("Choose participant type: ");

        String type = scanner.nextLine().trim();

        Participant participant;

        if (type.equals("1")) {

            System.out.print("Full name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Phone: ");
            String phone = scanner.nextLine().trim();

            participant = new Individual(
                    0,
                    name,
                    email,
                    phone
            );

        } else if (type.equals("2")) {

            System.out.print("Organization name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Representative name: ");
            String representative = scanner.nextLine().trim();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Phone: ");
            String phone = scanner.nextLine().trim();

            participant = new Organization(
                    0,
                    name,
                    email,
                    phone,
                    representative
            );

        } else {

            System.out.println("Invalid participant type.");
            return;
        }

        System.out.print("Choose username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Choose password: ");
        String password = scanner.nextLine();

        // Register participant.
        Participant registered =
                participantService.registerParticipant(participant);

        // Create login account linked to participant.
        authenticationService.createParticipantAccount(
                username,
                password,
                registered.getId()
        );

        System.out.println("\nAccount created successfully!");
        System.out.println("Participant ID: " + registered.getId());
        System.out.println("Username: " + username);
        System.out.println("You can now log in.");
    }
}
