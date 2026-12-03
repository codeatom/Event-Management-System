package app.management.event.service;

import app.management.event.exception.AuthenticationException;
import app.management.event.exception.CapacityExceededException;
import app.management.event.exception.EventValidationException;
import app.management.event.model.*;
import app.management.event.repository.EventRepository;
import app.management.event.repository.InvitationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private InvitationRepository invitationRepository;

    @Mock
    private AuthenticationService authenticationService;

    private EventServiceImpl eventService;

    private User admin;

    private LocalDateTime future;

    private Event event;

    @BeforeEach
    void setUp() {
        eventService = new EventServiceImpl(
                eventRepository,
                invitationRepository,
                authenticationService);

        admin = new User(1, "admin", "hash", UserRole.ADMIN, null);

        future = LocalDateTime.now().plusDays(10);

        event = new Event(
                1, "Conference", "Annual conference",
                future, future.plusHours(2),
                "Karlshamn", 100,
                EventStatus.UPCOMING, 1
        );

        lenient().when(authenticationService.getCurrentUser())
                .thenReturn(admin);
    }

    @Test
    void createEventSuccessfully() {
        when(eventRepository.create(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.createEvent(event);

        assertEquals("Conference", result.getTitle());
        assertEquals(EventStatus.UPCOMING, result.getStatus());
        assertEquals(1, result.getCreatedBy());

        verify(authenticationService).requireAdmin();
        verify(eventRepository).create(any(Event.class));
    }

    @Test
    void createEventRejectsEmptyTitle() {
        Event invalid = new Event(
                0, " ", "Description",
                future, future.plusHours(1),
                "Location", 10, EventStatus.UPCOMING, 1);

        assertThrows(EventValidationException.class,
                () -> eventService.createEvent(invalid));

        verify(eventRepository, never()).create(any());
    }

    @Test
    void createEventRejectsEmptyLocation() {
        Event invalid = new Event(
                0, "Title", "Description",
                future, future.plusHours(1),
                " ", 10, EventStatus.UPCOMING, 1);

        assertThrows(EventValidationException.class,
                () -> eventService.createEvent(invalid));
    }

    @Test
    void createEventRejectsInvalidTimeRange() {
        Event invalid = new Event(
                0, "Title", "Description",
                future.plusHours(2), future,
                "Location", 10, EventStatus.UPCOMING, 1);

        assertThrows(EventValidationException.class,
                () -> eventService.createEvent(invalid));
    }

    @Test
    void createEventRejectsPastStartTime() {
        LocalDateTime past = LocalDateTime.now().minusDays(1);

        Event invalid = new Event(
                0, "Title", "Description",
                past, past.plusHours(2),
                "Location", 10, EventStatus.UPCOMING, 1);

        assertThrows(EventValidationException.class,
                () -> eventService.createEvent(invalid));
    }

    @Test
    void createEventRejectsZeroCapacity() {
        Event invalid = new Event(
                0, "Title", "Description",
                future, future.plusHours(1),
                "Location", 0, EventStatus.UPCOMING, 1);

        assertThrows(EventValidationException.class,
                () -> eventService.createEvent(invalid));
    }

    @Test
    void createEventRequiresAdmin() {
        doThrow(new AuthenticationException("Administrator access required."))
                .when(authenticationService).requireAdmin();

        assertThrows(AuthenticationException.class,
                () -> eventService.createEvent(event));

        verifyNoInteractions(eventRepository);
    }

    @Test
    void findByIdReturnsEvent() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertEquals(Optional.of(event), eventService.findById(1));
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        when(eventRepository.findById(99))
                .thenReturn(Optional.empty());

        assertTrue(eventService.findById(99).isEmpty());
    }

    @Test
    void findAllEventsRequiresAdmin() {
        when(eventRepository.findAll()).thenReturn(List.of(event));

        assertEquals(1, eventService.findAllEvents().size());

        verify(authenticationService).requireAdmin();
    }

    @Test
    void getUpcomingEventsFiltersAndSortsEvents() {
        Event later = new Event(
                2, "Later", "", future.plusDays(2),
                future.plusDays(2).plusHours(1),
                "Location", 50, EventStatus.UPCOMING, 1);

        Event completed = new Event(
                3, "Completed", "", future,
                future.plusHours(1), "Location", 50,
                EventStatus.COMPLETED, 1);

        when(eventRepository.findUpcomingEvents())
                .thenReturn(List.of(later, completed, event));

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(2, result.size());
        assertEquals(event, result.get(0));
        assertEquals(later, result.get(1));
    }

    @Test
    void findByStatusDelegatesToRepository() {
        when(eventRepository.findByStatus(EventStatus.COMPLETED))
                .thenReturn(List.of());

        assertTrue(eventService.findByStatus(EventStatus.COMPLETED).isEmpty());

        verify(eventRepository).findByStatus(EventStatus.COMPLETED);
    }

    @Test
    void updateEventSuccessfully() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));
        when(invitationRepository.countAcceptedByEventId(1))
                .thenReturn(20);
        when(eventRepository.update(event)).thenReturn(true);

        assertTrue(eventService.updateEvent(event));
    }

    @Test
    void updateEventRejectsMissingEvent() {
        when(eventRepository.findById(99))
                .thenReturn(Optional.empty());

        Event missing = new Event(
                99, "Title", "", future,
                future.plusHours(1), "Location", 10,
                EventStatus.UPCOMING, 1);

        assertThrows(EventValidationException.class,
                () -> eventService.updateEvent(missing));
    }

    @Test
    void updateEventRejectsCancelledEvent() {
        event.setStatus(EventStatus.CANCELLED);

        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertThrows(EventValidationException.class,
                () -> eventService.updateEvent(event));
    }

    @Test
    void updateEventRejectsCompletedEvent() {
        event.setStatus(EventStatus.COMPLETED);

        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertThrows(EventValidationException.class,
                () -> eventService.updateEvent(event));
    }

    @Test
    void updateEventRejectsCapacityBelowAcceptedCount() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));
        when(invitationRepository.countAcceptedByEventId(1))
                .thenReturn(80);

        event.setCapacity(50);

        assertThrows(CapacityExceededException.class,
                () -> eventService.updateEvent(event));

        verify(eventRepository, never()).update(any());
    }

    @Test
    void cancelEventSuccessfully() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));
        when(eventRepository.update(event)).thenReturn(true);

        assertTrue(eventService.cancelEvent(1));
        assertEquals(EventStatus.CANCELLED, event.getStatus());
    }

    @Test
    void cancelEventRejectsMissingEvent() {
        when(eventRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(EventValidationException.class,
                () -> eventService.cancelEvent(99));
    }

    @Test
    void cancelEventRejectsAlreadyCancelledEvent() {
        event.setStatus(EventStatus.CANCELLED);

        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertThrows(EventValidationException.class,
                () -> eventService.cancelEvent(1));
    }

    @Test
    void deleteEventSuccessfully() {
        when(eventRepository.delete(1)).thenReturn(true);

        assertTrue(eventService.deleteEvent(1));

        verify(authenticationService).requireAdmin();
    }

    @Test
    void getAvailableSpotsCalculatesCorrectly() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));
        when(invitationRepository.countAcceptedByEventId(1))
                .thenReturn(30);

        assertEquals(70, eventService.getAvailableSpots(1));
    }

    @Test
    void getAvailableSpotsNeverReturnsNegative() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));
        when(invitationRepository.countAcceptedByEventId(1))
                .thenReturn(120);

        assertEquals(0, eventService.getAvailableSpots(1));
    }

    @Test
    void getAvailableSpotsThrowsWhenEventMissing() {
        when(eventRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(EventValidationException.class,
                () -> eventService.getAvailableSpots(99));
    }

    @Test
    void getRecentlyConcludedEventsReturnsLatestTen() {
        LocalDateTime now = LocalDateTime.now();

        List<Event> completed = java.util.stream.IntStream.range(0, 12)
                .mapToObj(i -> new Event(
                        i, "Event " + i, "",
                        now.minusDays(i + 2),
                        now.minusDays(i + 1),
                        "Location", 10,
                        EventStatus.COMPLETED, 1))
                .toList();

        when(eventRepository.findByStatus(EventStatus.COMPLETED))
                .thenReturn(completed);

        List<Event> result = eventService.getRecentlyConcludedEvents();

        assertEquals(10, result.size());

        assertTrue(result.get(0).getEndTime()
                .isAfter(result.get(1).getEndTime()));
    }
}
