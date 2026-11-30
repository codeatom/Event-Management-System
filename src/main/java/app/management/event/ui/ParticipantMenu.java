package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.model.User;
import app.management.event.service.AuthenticationService;
import app.management.event.service.EventService;
import app.management.event.service.InvitationService;

import java.util.Scanner;

public class ParticipantMenu {

    private final Scanner scanner;
    private final AuthenticationService authenticationService;
    private final EventService eventService;
    private final InvitationService invitationService;

    public ParticipantMenu(
            Scanner scanner,
            AuthenticationService authenticationService,
            EventService eventService,
            InvitationService invitationService) {

        this.scanner = scanner;
        this.authenticationService = authenticationService;
        this.eventService = eventService;
        this.invitationService = invitationService;
    }

    public void show() {

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("       PARTICIPANT MENU");
            System.out.println("================================");
            System.out.println("1. View upcoming events");
            System.out.println("2. View my invitations");
            System.out.println("3. View my participations");
            System.out.println("4. View my cancelled events");
            System.out.println("5. Respond to invitation");
            System.out.println("6. Logout");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {

                switch (choice) {

                    case "1" -> eventService.getUpcomingEvents()
                            .forEach(System.out::println);

                    case "2" -> showMyInvitations();

                    case "3" -> showMyParticipations();

                    case "4" -> showMyCancelledEvents();

                    case "5" -> respondToInvitation();

                    case "6" -> running = false;

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                ExceptionHandler.handle(e);
            }
        }
    }

    private void showMyInvitations() {

        User user = authenticationService.getCurrentUser();

        invitationService.getInvitationsForParticipant(user.getParticipantId())
                .forEach(System.out::println);
    }

    private void showMyParticipations() {

        User user = authenticationService.getCurrentUser();

        invitationService
                .getInvitationsForParticipant(user.getParticipantId())
                .stream()
                .filter(i -> i.getStatus().name().equals("ACCEPTED"))
                .forEach(System.out::println);
    }

    private void showMyCancelledEvents() {

        User user = authenticationService.getCurrentUser();

        invitationService.getInvitationsForParticipant(user.getParticipantId())
                .stream()
                .filter(i -> i.getEvent().getStatus().name().equals("CANCELLED"))
                .forEach(System.out::println);
    }

    private void respondToInvitation() {

        System.out.print("Invitation ID: ");
        long id = Long.parseLong(scanner.nextLine());

        System.out.println("1. Accept");
        System.out.println("2. Decline");

        String choice = scanner.nextLine();

        switch (choice) {

            case "1" -> invitationService
                    .updateInvitationStatus(id, app.management.event.model.InvitationStatus.ACCEPTED);

            case "2" -> invitationService
                    .updateInvitationStatus(id, app.management.event.model.InvitationStatus.DECLINED
            );

            default -> System.out.println("Invalid option.");
        }

        System.out.println("Invitation response processed.");
    }
}