package app.management.event.ui;

import app.management.event.exception.ExceptionHandler;
import app.management.event.model.Event;
import app.management.event.model.EventStatus;
import app.management.event.service.AuthenticationService;
import app.management.event.service.EventService;
import app.management.event.util.DateTimeUtil;

import java.util.Scanner;

public class EventMenu {

    private final Scanner scanner;
    private final EventService eventService;
    private final AuthenticationService authenticationService;

    public EventMenu(Scanner scanner, EventService eventService, AuthenticationService authenticationService) {
        this.scanner = scanner;
        this.eventService = eventService;
        this.authenticationService = authenticationService;
    }

    public void showAdminMenu() {

        authenticationService.requireAdmin();

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("          EVENT MENU");
            System.out.println("================================");
            System.out.println("1. Create event");
            System.out.println("2. View all events");
            System.out.println("3. View upcoming events");
            System.out.println("4. Update event");
            System.out.println("5. Cancel event");
            System.out.println("6. Delete event");
            System.out.println("7. View available spots");
            System.out.println("8. Back");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {

                switch (choice) {

                    case "1" -> createEvent();

                    case "2" -> eventService.findAllEvents()
                            .forEach(System.out::println);

                    case "3" -> eventService.getUpcomingEvents()
                            .forEach(System.out::println);

                    case "4" -> updateEvent();

                    case "5" -> cancelEvent();

                    case "6" -> deleteEvent();

                    case "7" -> showAvailableSpots();

                    case "8" -> running = false;

                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                ExceptionHandler.handle(e);
            }
        }
    }

    private void createEvent() {

        System.out.print("Event title: ");
        String title = scanner.nextLine();

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Start time (yyyy-MM-dd HH:mm): ");
        var startTime = DateTimeUtil.parseDateTime(scanner.nextLine());

        System.out.print("End time (yyyy-MM-dd HH:mm): ");
        var endTime = DateTimeUtil.parseDateTime(scanner.nextLine());

        System.out.print("Location: ");
        String location = scanner.nextLine();

        System.out.print("Capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        Event event = new Event(
                0,
                title,
                description,
                startTime,
                endTime,
                location,
                capacity,
                EventStatus.UPCOMING,
                0
        );

        Event created = eventService.createEvent(event);

        System.out.println("Event created successfully.");
        System.out.println("Event ID: " + created.getId());
    }

    private void updateEvent() {

        System.out.print("Event ID: ");
        long id = Long.parseLong(scanner.nextLine());

        Event event = eventService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));

        System.out.print("New title: ");
        event.setTitle(scanner.nextLine());

        System.out.print("New description: ");
        event.setDescription(scanner.nextLine());

        System.out.print("New start time: ");
        event.setStartTime(DateTimeUtil.parseDateTime(scanner.nextLine()));

        System.out.print("New end time: ");
        event.setEndTime(DateTimeUtil.parseDateTime(scanner.nextLine()));

        System.out.print("New location: ");
        event.setLocation(scanner.nextLine());

        System.out.print("New capacity: ");
        event.setCapacity(Integer.parseInt(scanner.nextLine()));

        eventService.updateEvent(event);

        System.out.println("Event updated successfully.");
    }

    private void cancelEvent() {

        System.out.print("Event ID to cancel: ");

        long id = Long.parseLong(scanner.nextLine());

        eventService.cancelEvent(id);

        System.out.println("Event cancelled successfully.");
    }

    private void deleteEvent() {

        System.out.print("Event ID to delete: ");

        long id = Long.parseLong(scanner.nextLine());

        eventService.deleteEvent(id);

        System.out.println("Event deleted successfully.");
    }

    private void showAvailableSpots() {

        System.out.print("Event ID: ");

        long id = Long.parseLong(scanner.nextLine());

        int available = eventService.getAvailableSpots(id);

        System.out.println("Available spots: " + available);
    }
}