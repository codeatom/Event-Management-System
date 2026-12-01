package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.model.InvitationStatus;
import app.management.event.service.AuthenticationService;
import app.management.event.service.InvitationService;

import java.util.Scanner;

public class InvitationMenu {

    private final Scanner scanner;
    private final InvitationService invitationService;
    private final AuthenticationService authenticationService;

    public InvitationMenu(
            Scanner scanner,
            InvitationService invitationService, AuthenticationService authenticationService) {

        this.scanner = scanner;
        this.invitationService = invitationService;
        this.authenticationService = authenticationService;
    }

    public void showAdminMenu() {

        authenticationService.requireAdmin();

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("       INVITATION MENU");
            System.out.println("================================");
            System.out.println("1. Invite participant");
            System.out.println("2. View invitations for event");
            System.out.println("3. View all invitations");
            System.out.println("4. Search by status");
            System.out.println("5. View attendance list");
            System.out.println("6. Delete invitation");
            System.out.println("7. Back");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {

                switch (choice) {

                    case "1" -> inviteParticipant();

                    case "2" -> viewEventInvitations();

                    case "3" -> invitationService.findAll()
                            .forEach(System.out::println);

                    case "4" -> searchByStatus();

                    case "5" -> viewAttendanceList();

                    case "6" -> deleteInvitation();

                    case "7" -> running = false;

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                ExceptionHandler.handle(e);
            }
        }
    }

    private void inviteParticipant() {

        System.out.print("Event ID: ");
        long eventId = Long.parseLong(scanner.nextLine());

        System.out.print("Participant ID: ");
        long participantId = Long.parseLong(scanner.nextLine());

        invitationService.inviteParticipant(eventId, participantId);

        System.out.println("Invitation created successfully.");
    }

    private void viewEventInvitations() {

        System.out.print("Event ID: ");

        long eventId = Long.parseLong(scanner.nextLine());

        invitationService.getInvitationsForEvent(eventId)
                .forEach(System.out::println);
    }

    private void searchByStatus() {

        System.out.println("1. PENDING");
        System.out.println("2. ACCEPTED");
        System.out.println("3. DECLINED");

        String choice = scanner.nextLine();

        InvitationStatus status = switch (choice) {
            case "1" -> InvitationStatus.PENDING;
            case "2" -> InvitationStatus.ACCEPTED;
            case "3" -> InvitationStatus.DECLINED;
            default -> throw new IllegalArgumentException("Invalid invitation status.");
        };

        invitationService.findByStatus(status)
                .forEach(System.out::println);
    }

    private void viewAttendanceList() {

        System.out.print("Event ID: ");

        long eventId = Long.parseLong(scanner.nextLine());

        System.out.println("\nACCEPTED PARTICIPANTS");

        invitationService.getAttendanceList(eventId).forEach(invitation ->
                System.out.println(invitation.getParticipant().getDescription()));
    }

    private void deleteInvitation() {

        System.out.print("Invitation ID: ");

        long id = Long.parseLong(scanner.nextLine());

        invitationService.deleteInvitation(id);

        System.out.println("Invitation deleted successfully.");
    }
}