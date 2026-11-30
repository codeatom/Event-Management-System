package app.management.event.repository;

import app.management.event.model.Event;
import app.management.event.model.EventStatus;

import java.util.List;
import java.util.Optional;

public interface EventRepository {

    Event create(Event event);

    Optional<Event> findById(long id);

    List<Event> findAll();

    List<Event> findUpcomingEvents();

    List<Event> findByStatus(EventStatus status);

    boolean update(Event event);

    boolean delete(long id);
}