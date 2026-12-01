package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.model.*;
import app.management.event.service.AuthenticationService;
import app.management.event.service.EventService;
import app.management.event.service.InvitationService;
import app.management.event.service.ParticipantService;

import java.util.List;
import java.util.Scanner;

public class ParticipantMenu {

    private final Scanner scanner;
    private final AuthenticationService authenticationService;
    private final EventService eventService;
    private final InvitationService invitationService;
    private final ParticipantService participantService;

    public ParticipantMenu(
            Scanner scanner,
            AuthenticationService authenticationService,
            EventService eventService,
            InvitationService invitationService,
            ParticipantService participantService) {

        this.scanner = scanner;
        this.authenticationService = authenticationService;
        this.eventService = eventService;
        this.invitationService = invitationService;
        this.participantService = participantService;
    }

    public void showAdminMenu() {

        authenticationService.requireAdmin();

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("     PARTICIPANT MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. Register individual");
            System.out.println("2. Register organization");
            System.out.println("3. View all participants");
            System.out.println("4. Find participant by ID");
            System.out.println("5. Update participant");
            System.out.println("6. Delete participant");
            System.out.println("7. Back");
            System.out.println("================================");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1" -> registerIndividual();

                    case "2" -> registerOrganization();

                    case "3" -> viewAllParticipants();

                    case "4" -> findParticipant();

                    case "5" -> updateParticipant();

                    case "6" -> deleteParticipant();

                    case "7" -> running = false;

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                ExceptionHandler.handle(e);
            }
        }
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

        List<Invitation> invitations = invitationService
                .getInvitationsForParticipant(user.getParticipantId());

        if (invitations.isEmpty()) {
            System.out.println("\nNo invitations linked to your account were found.");
        } else {
            System.out.println("\nYour invitations:");
            invitations.forEach(System.out::println);
        }
    }

    private void showMyParticipations() {

        User user = authenticationService.getCurrentUser();

        List<Invitation> acceptedInvitations = invitationService
                .getInvitationsForParticipant(user.getParticipantId())
                .stream()
                .filter(i -> i.getStatus().name().equals("ACCEPTED"))
                .toList();

        if (acceptedInvitations.isEmpty()) {
            System.out.println("\nNo events you participated in were found.");
        } else {
            System.out.println("\nYour participations:");
            acceptedInvitations.forEach(System.out::println);
        }
    }

    private void showMyCancelledEvents() {

        User user = authenticationService.getCurrentUser();

        List<Invitation> cancelledInvitations = invitationService
                .getInvitationsForParticipant(user.getParticipantId())
                .stream()
                .filter(i -> i.getEvent().getStatus() == EventStatus.CANCELLED)
                .toList();

        if (cancelledInvitations.isEmpty()) {
            System.out.println("\nNo cancelled events linked to your account were found..");
        } else {
            System.out.println("\nYour cancelled events:");
            cancelledInvitations.forEach(System.out::println);
        }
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

    private void registerIndividual() {

        authenticationService.requireAdmin();

        System.out.println("\n====== REGISTER INDIVIDUAL ======");

        System.out.print("Full name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        Participant participant = new Individual(
                0,
                name,
                email,
                phone
        );

        Participant registered = participantService.registerParticipant(participant);

        System.out.println("\nIndividual registered successfully.");
        System.out.println("Participant ID: " + registered.getId());
    }

    private void registerOrganization() {

        authenticationService.requireAdmin();

        System.out.println("\n====== REGISTER ORGANIZATION ======");

        System.out.print("Organization name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Representative name: ");
        String representativeName = scanner.nextLine().trim();

        System.out.print("Organization email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Organization phone: ");
        String phone = scanner.nextLine().trim();

        Participant participant = new Organization(
                0,
                name,
                email,
                phone,
                representativeName
        );

        Participant registered =
                participantService.registerParticipant(participant);

        System.out.println("\nOrganization registered successfully.");
        System.out.println("Participant ID: " + registered.getId());
    }

    private void viewAllParticipants() {

        authenticationService.requireAdmin();

        System.out.println("\n====== REGISTERED PARTICIPANTS ======");

        var participants = participantService.findAll();

        if (participants.isEmpty()) {
            System.out.println("No participants registered.");
            return;
        }

        participants.stream()
                .sorted(java.util.Comparator.comparingLong(Participant::getId))
                .forEach(participant -> {
                    System.out.println("--------------------------------");
                    System.out.println("Participant ID: " + participant.getId());
                    System.out.println(participant.getDescription());
                });

        System.out.println("--------------------------------");
        System.out.println("Total participants: " + participants.size());
    }

    private void findParticipant() {

        authenticationService.requireAdmin();

        System.out.println("\n====== FIND PARTICIPANT ======");

        System.out.print("Enter participant ID: ");

        long id = readParticipantId();

        Participant participant = participantService.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Participant with ID " + id + " not found."
                        )
                );

        System.out.println("\nParticipant found:");
        System.out.println("Participant ID: " + participant.getId());
        System.out.println(participant.getDescription());
    }

    /**
     *
     * Participant type cannot be changed during an update.
     */
    private void updateParticipant() {

        authenticationService.requireAdmin();

        System.out.println("\n====== UPDATE PARTICIPANT ======");

        System.out.print("Enter participant ID: ");

        long id = readParticipantId();

        Participant existing = participantService.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Participant with ID " + id + " not found."
                        )
                );

        System.out.println("\nCurrent participant details:");
        System.out.println(existing.getDescription());

        System.out.println("\nEnter the new details.");

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        Participant updated;

        if (existing instanceof Organization organization) {

            System.out.print("Representative name: ");
            String representativeName = scanner.nextLine().trim();

            updated = new Organization(
                    id,
                    name,
                    email,
                    phone,
                    representativeName
            );

        } else {

            updated = new Individual(
                    id,
                    name,
                    email,
                    phone
            );
        }

        if (participantService.updateParticipant(updated)) {

            System.out.println("\nParticipant updated successfully.");

        } else {

            System.out.println("\nParticipant could not be updated.");
        }
    }

    private void deleteParticipant() {

        authenticationService.requireAdmin();

        System.out.println("\n====== DELETE PARTICIPANT ======");

        System.out.print("Enter participant ID: ");

        long id = readParticipantId();

        Participant participant = participantService.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Participant with ID " + id + " not found."
                        )
                );

        System.out.println("\nParticipant details:");
        System.out.println(participant.getDescription());

        System.out.print("\nAre you sure you want to delete this participant? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        if (participantService.deleteParticipant(id)) {

            System.out.println("Participant deleted successfully.");

        } else {

            System.out.println("Participant could not be deleted.");
        }
    }

    private long readParticipantId() {

        String input = scanner.nextLine().trim();

        try {

            long id = Long.parseLong(input);

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Participant ID must be greater than zero."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Please enter a valid numeric participant ID."
            );
        }
    }
}