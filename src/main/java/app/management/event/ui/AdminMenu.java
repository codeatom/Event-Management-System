package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.model.Individual;
import app.management.event.model.Organization;
import app.management.event.model.Participant;
import app.management.event.service.AuthenticationService;
import app.management.event.service.ParticipantService;

import java.util.Scanner;

/**
 * Administrator menu.
 *
 * Allows administrators to manage participants,
 * events and invitations, and terminate the application.
 */
public class AdminMenu {

    private final Scanner scanner;
    private final AuthenticationService authenticationService;
    private final ApplicationController applicationController;

    private final EventMenu eventMenu;
    private final InvitationMenu invitationMenu;
    private final ParticipantMenu participantMenu;

    public AdminMenu(
            Scanner scanner,
            AuthenticationService authenticationService,
            EventMenu eventMenu,
            InvitationMenu invitationMenu,
            ApplicationController applicationController,
            ParticipantMenu participantMenu) {

        this.scanner = scanner;
        this.authenticationService = authenticationService;
        this.eventMenu = eventMenu;
        this.invitationMenu = invitationMenu;
        this.applicationController = applicationController;
        this.participantMenu = participantMenu;
    }

    /**
     * Displays the administrator menu.
     */
    public void show() {

        authenticationService.requireAdmin();

        boolean running = true;

        while (running && applicationController.isRunning()) {

            System.out.println("\n================================");
            System.out.println("          ADMIN MENU");
            System.out.println("================================");
            System.out.println("1. Manage participants");
            System.out.println("2. Manage events");
            System.out.println("3. Manage invitations");
            System.out.println("4. Logout");
            System.out.println("0. Exit application");
            System.out.println("================================");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1" -> participantMenu.showAdminMenu();

                    case "2" -> eventMenu.showAdminMenu();

                    case "3" -> invitationMenu.showAdminMenu();

                    case "4" -> running = false;

                    case "0" -> applicationController.exit();

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {

                ExceptionHandler.handle(e);
            }
        }
    }

}
