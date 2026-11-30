package app.management.event.service;

import app.management.event.model.Event;
import app.management.event.model.EventStatus;

import java.util.List;
import java.util.Optional;

public interface EventService {

    Event createEvent(Event event);

    Optional<Event> findById(long id);

    List<Event> findAllEvents();

    List<Event> getUpcomingEvents();

    List<Event> findByStatus(EventStatus status);

    boolean updateEvent(Event event);

    boolean cancelEvent(long id);

    int getAvailableSpots(long eventId);

    List<Event> getRecentlyConcludedEvents();

    boolean deleteEvent(long id);
}