package app.management.event.service;

import app.management.event.exception.CapacityExceededException;
import app.management.event.exception.EventValidationException;
import app.management.event.model.*;
import app.management.event.repository.EventRepository;
import app.management.event.repository.InvitationRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final InvitationRepository invitationRepository;
    private final AuthenticationService authenticationService;

    public EventServiceImpl(
            EventRepository eventRepository,
            InvitationRepository invitationRepository,
            AuthenticationService authenticationService) {

        this.eventRepository = eventRepository;
        this.invitationRepository = invitationRepository;
        this.authenticationService = authenticationService;
    }

    @Override
    public Event createEvent(Event event) {

        authenticationService.requireAdmin();

        validateEvent(event);

        // The authenticated administrator owns the event.
        Event newEvent = new Event(
                0,
                event.getTitle(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime(),
                event.getLocation(),
                event.getCapacity(),
                EventStatus.UPCOMING,
                authenticationService.getCurrentUser().getId()
        );

        return eventRepository.create(newEvent);
    }

    @Override
    public Optional<Event> findById(long id) {
        return eventRepository.findById(id);
    }

    @Override
    public List<Event> findAllEvents() {
        authenticationService.requireAdmin();
        return eventRepository.findAll();
    }

    @Override
    public List<Event> getUpcomingEvents() {

        return eventRepository.findUpcomingEvents()
                .stream()
                .filter(Event::isUpcoming)
                .sorted(Comparator.comparing(Event::getStartTime))
                .toList();
    }

    @Override
    public List<Event> findByStatus(EventStatus status) {
        return eventRepository.findByStatus(status);
    }

    @Override
    public boolean updateEvent(Event event) {

        authenticationService.requireAdmin();

        validateEvent(event);

        Event existing = eventRepository.findById(event.getId())
                .orElseThrow(() -> new EventValidationException("Event not found."));

        if (existing.getStatus() == EventStatus.CANCELLED
                || existing.getStatus() == EventStatus.COMPLETED) {

            throw new EventValidationException("Cancelled or completed events cannot be edited.");
        }

        int accepted = invitationRepository.countAcceptedByEventId(event.getId());

        if (event.getCapacity() < accepted) {
            throw new CapacityExceededException("Capacity cannot be lower than the number "
                    + "of accepted participants (" + accepted + ").");
        }

        return eventRepository.update(event);
    }

    @Override
    public boolean cancelEvent(long id) {

        authenticationService.requireAdmin();

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventValidationException("Event not found."));

        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new EventValidationException("Event is already cancelled.");
        }

        event.setStatus(EventStatus.CANCELLED);

        return eventRepository.update(event);
    }

    @Override
    public boolean deleteEvent(long id) {

        authenticationService.requireAdmin();

        return eventRepository.delete(id);
    }

    @Override
    public int getAvailableSpots(long eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventValidationException("Event not found."));

        int accepted = invitationRepository.countAcceptedByEventId(eventId);

        return Math.max(0, event.getCapacity() - accepted);
    }

    @Override
    public List<Event> getRecentlyConcludedEvents() {

        return eventRepository.findByStatus(EventStatus.COMPLETED)
                .stream()
                .filter(event ->
                        event.getEndTime().isBefore(LocalDateTime.now()))
                .sorted(Comparator.comparing(Event::getEndTime).reversed())
                .limit(10)
                .toList();
    }

    private void validateEvent(Event event) {

        if (event.getTitle() == null || event.getTitle().isBlank()) {
            throw new EventValidationException("Event title cannot be empty.");
        }

        if (event.getLocation() == null || event.getLocation().isBlank()) {
            throw new EventValidationException("Event location cannot be empty.");
        }

        if (event.getStartTime() == null || event.getEndTime() == null) {
            throw new EventValidationException("Event start and end times are required.");
        }

        if (!event.getEndTime().isAfter(event.getStartTime())) {
            throw new EventValidationException("Event end time must be after start time.");
        }

        if (!event.getStartTime().isAfter(LocalDateTime.now())) {
            throw new EventValidationException("Event must start in the future.");
        }

        if (event.getCapacity() <= 0) {
            throw new EventValidationException("Event capacity must be greater than zero.");
        }
    }
}