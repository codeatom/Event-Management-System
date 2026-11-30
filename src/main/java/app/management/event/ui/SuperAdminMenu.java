package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.service.AuthenticationService;

import java.util.Scanner;

/**
 * Super administrator menu.
 *
 * Allows the super administrator to create administrators,
 * manage the application and terminate the application.
 */
public class SuperAdminMenu {

    private final Scanner scanner;
    private final AuthenticationService authenticationService;
    private final ApplicationController applicationController;

    private final AdminMenu adminMenu;

    public SuperAdminMenu(
            Scanner scanner,
            AuthenticationService authenticationService,
            AdminMenu adminMenu,
            ApplicationController applicationController) {

        this.scanner = scanner;
        this.authenticationService = authenticationService;
        this.adminMenu = adminMenu;
        this.applicationController = applicationController;
    }

    /**
     * Displays the super administrator menu.
     */
    public void show() {

        authenticationService.requireSuperAdmin();

        boolean running = true;

        while (running && applicationController.isRunning()) {

            System.out.println("\n================================");
            System.out.println("       SUPER ADMIN MENU");
            System.out.println("================================");
            System.out.println("1. Create administrator");
            System.out.println("2. Manage application");
            System.out.println("3. Logout");
            System.out.println("0. Exit application");
            System.out.println("================================");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1" -> createAdmin();

                    case "2" -> adminMenu.show();

                    case "3" -> running = false;

                    case "0" -> applicationController.exit();

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {

                ExceptionHandler.handle(e);
            }
        }
    }

    /**
     * Creates a new administrator account.
     * Only the super administrator can perform this operation.
     */
    private void createAdmin() {

        authenticationService.requireSuperAdmin();

        System.out.print("New administrator username: ");
        String username = scanner.nextLine().trim();

        System.out.print("New administrator password: ");
        String password = scanner.nextLine();

        authenticationService.createAdmin(username, password);

        System.out.println("Administrator created successfully.");
    }
}
