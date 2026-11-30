package app.management.event;

import app.management.event.database.DatabaseInitializer;
import app.management.event.repository.*;
import app.management.event.service.*;
import app.management.event.ui.*;

import java.util.Scanner;


public class Main {

    public static void main(String[] args) {

        try {

            // Initialize the database.
            DatabaseInitializer.initialize();


            // Create one shared Scanner.
            Scanner scanner =
                    new Scanner(System.in);


            // Create repositories.
            UserRepository userRepository =
                    new UserRepositoryImpl();

            EventRepository eventRepository =
                    new EventRepositoryImpl();

            ParticipantRepository participantRepository =
                    new ParticipantRepositoryImpl();

            InvitationRepository invitationRepository =
                    new InvitationRepositoryImpl(
                            eventRepository,
                            participantRepository
                    );


            // Create authentication service.
            AuthenticationService authenticationService =
                    new AuthenticationServiceImpl(
                            userRepository
                    );


            // Create application controller.
            ApplicationController applicationController =
                    new ApplicationController(
                            authenticationService
                    );


            // Create other services.
            ParticipantService participantService =
                    new ParticipantServiceImpl(
                            participantRepository
                    );

            EventService eventService =
                    new EventServiceImpl(
                            eventRepository,
                            invitationRepository,
                            authenticationService
                    );

            InvitationService invitationService =
                    new InvitationServiceImpl(
                            invitationRepository,
                            eventRepository,
                            participantRepository,
                            authenticationService
                    );


            // Create menus.
            EventMenu eventMenu =
                    new EventMenu(
                            scanner,
                            eventService,
                            authenticationService
                    );

            InvitationMenu invitationMenu =
                    new InvitationMenu(
                            scanner,
                            invitationService,
                            authenticationService
                    );

            ParticipantMenu participantMenu =
                    new ParticipantMenu(
                            scanner,
                            authenticationService,
                            eventService,
                            invitationService,
                            participantService
                    );

            AdminMenu adminMenu =
                    new AdminMenu(
                            scanner,
                            authenticationService,
                            eventMenu,
                            invitationMenu,
                            applicationController,
                            participantMenu
                    );

            SuperAdminMenu superAdminMenu =
                    new SuperAdminMenu(
                            scanner,
                            authenticationService,
                            adminMenu,
                            applicationController
                    );


            // Create the main menu.
            ConsoleMenu consoleMenu =
                    new ConsoleMenu(
                            scanner,
                            applicationController,
                            eventService,
                            participantMenu,
                            adminMenu,
                            superAdminMenu,
                            authenticationService
                    );


            // Start the application.
            consoleMenu.start();

        } catch (Exception e) {
            System.err.println("Application could not start: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
