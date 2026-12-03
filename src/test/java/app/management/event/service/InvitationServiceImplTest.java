package app.management.event.service;

import app.management.event.exception.AuthenticationException;
import app.management.event.exception.DuplicateInvitationException;
import app.management.event.exception.EventValidationException;
import app.management.event.model.*;
import app.management.event.repository.EventRepository;
import app.management.event.repository.InvitationRepository;
import app.management.event.repository.ParticipantRepository;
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
class InvitationServiceImplTest {

    @Mock
    private InvitationRepository invitationRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @Mock
    private AuthenticationService authenticationService;

    private InvitationServiceImpl invitationService;

    private Event event;
    private Participant participant;
    private Invitation invitation;

    private User admin;
    private User participantUser;

    @BeforeEach
    void setUp() {
        invitationService = new InvitationServiceImpl(
                invitationRepository,
                eventRepository,
                participantRepository,
                authenticationService
        );

        LocalDateTime start = LocalDateTime.now().plusDays(5);

        event = new Event(
                1, "Conference", "Annual conference",
                start, start.plusHours(2),
                "Karlshamn", 100,
                EventStatus.UPCOMING, 1
        );

        participant = new Individual(
                10, "John Doe", "john@example.com", "0701234567"
        );

        invitation = new Invitation(
                1, event, participant,
                InvitationStatus.PENDING,
                LocalDateTime.now()
        );

        admin = new User(
                1, "admin", "hash", UserRole.ADMIN, null
        );

        participantUser = new User(
                2, "john", "hash", UserRole.PARTICIPANT, 10L
        );
    }

    @Test
    void inviteParticipantSuccessfully() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        when(participantRepository.findById(10))
                .thenReturn(Optional.of(participant));

        when(invitationRepository.existsByEventAndParticipant(1, 10))
                .thenReturn(false);

        when(invitationRepository.create(any(Invitation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Invitation result = invitationService.inviteParticipant(1, 10);

        assertNotNull(result);
        assertEquals(event, result.getEvent());
        assertEquals(participant, result.getParticipant());
        assertEquals(InvitationStatus.PENDING, result.getStatus());

        verify(authenticationService).requireAdmin();
        verify(invitationRepository).create(any(Invitation.class));
    }

    @Test
    void inviteParticipantRequiresAdmin() {
        doThrow(new AuthenticationException("Administrator access required."))
                .when(authenticationService).requireAdmin();

        assertThrows(AuthenticationException.class,
                () -> invitationService.inviteParticipant(1, 10));

        verifyNoInteractions(eventRepository, participantRepository);
    }

    @Test
    void inviteParticipantRejectsMissingEvent() {
        when(eventRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(EventValidationException.class,
                () -> invitationService.inviteParticipant(99, 10));
    }

    @Test
    void inviteParticipantRejectsCancelledEvent() {
        event.setStatus(EventStatus.CANCELLED);

        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertThrows(EventValidationException.class,
                () -> invitationService.inviteParticipant(1, 10));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void inviteParticipantRejectsCompletedEvent() {
        event.setStatus(EventStatus.COMPLETED);

        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertThrows(EventValidationException.class,
                () -> invitationService.inviteParticipant(1, 10));
    }

    @Test
    void inviteParticipantRejectsStartedEvent() {
        LocalDateTime past = LocalDateTime.now().minusHours(2);

        event = new Event(
                1, "Conference", "",
                past, past.plusHours(3),
                "Location", 100,
                EventStatus.UPCOMING, 1
        );

        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        assertThrows(EventValidationException.class,
                () -> invitationService.inviteParticipant(1, 10));
    }

    @Test
    void inviteParticipantRejectsMissingParticipant() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        when(participantRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> invitationService.inviteParticipant(1, 99));
    }

    @Test
    void inviteParticipantRejectsDuplicateInvitation() {
        when(eventRepository.findById(1))
                .thenReturn(Optional.of(event));

        when(participantRepository.findById(10))
                .thenReturn(Optional.of(participant));

        when(invitationRepository.existsByEventAndParticipant(1, 10))
                .thenReturn(true);

        assertThrows(DuplicateInvitationException.class,
                () -> invitationService.inviteParticipant(1, 10));

        verify(invitationRepository, never()).create(any());
    }

    @Test
    void findByIdReturnsInvitation() {
        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.isAuthenticated())
                .thenReturn(false);

        assertEquals(Optional.of(invitation),
                invitationService.findById(1));
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        when(invitationRepository.findById(99))
                .thenReturn(Optional.empty());

        when(authenticationService.isAuthenticated())
                .thenReturn(false);

        assertTrue(invitationService.findById(99).isEmpty());
    }

    @Test
    void participantCanFindOwnInvitation() {
        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.isAuthenticated())
                .thenReturn(true);

        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        assertEquals(Optional.of(invitation),
                invitationService.findById(1));
    }

    @Test
    void participantCannotFindAnotherParticipantsInvitation() {
        User anotherParticipant = new User(
                3, "another", "hash",
                UserRole.PARTICIPANT, 20L
        );

        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.isAuthenticated())
                .thenReturn(true);

        when(authenticationService.getCurrentUser())
                .thenReturn(anotherParticipant);

        assertThrows(AuthenticationException.class,
                () -> invitationService.findById(1));
    }

    @Test
    void findAllRequiresAdmin() {
        when(invitationRepository.findAll())
                .thenReturn(List.of(invitation));

        assertEquals(1, invitationService.findAll().size());

        verify(authenticationService).requireAdmin();
    }

    @Test
    void getInvitationsForEventRequiresAdmin() {
        when(invitationRepository.findByEventId(1))
                .thenReturn(List.of(invitation));

        assertEquals(1,
                invitationService.getInvitationsForEvent(1).size());

        verify(authenticationService).requireAdmin();
    }

    @Test
    void participantCanGetOwnInvitations() {
        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        when(invitationRepository.findByParticipantId(10))
                .thenReturn(List.of(invitation));

        assertEquals(1,
                invitationService.getInvitationsForParticipant(10).size());
    }

    @Test
    void participantCannotGetAnotherParticipantsInvitations() {
        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        assertThrows(AuthenticationException.class,
                () -> invitationService.getInvitationsForParticipant(20));

        verify(invitationRepository, never()).findByParticipantId(anyLong());
    }

    @Test
    void adminCanGetParticipantInvitations() {
        when(authenticationService.getCurrentUser())
                .thenReturn(admin);

        when(invitationRepository.findByParticipantId(10))
                .thenReturn(List.of(invitation));

        assertEquals(1,
                invitationService.getInvitationsForParticipant(10).size());

        verify(authenticationService).requireAdmin();
    }

    @Test
    void findByStatusRequiresAdmin() {
        when(invitationRepository.findByStatus(InvitationStatus.PENDING))
                .thenReturn(List.of(invitation));

        assertEquals(1,
                invitationService.findByStatus(InvitationStatus.PENDING).size());

        verify(authenticationService).requireAdmin();
    }

    @Test
    void getAttendanceListReturnsAcceptedInvitations() {
        Invitation accepted = new Invitation(
                2, event, participant,
                InvitationStatus.ACCEPTED,
                LocalDateTime.now()
        );

        when(invitationRepository.findAcceptedByEventId(1))
                .thenReturn(List.of(accepted));

        List<Invitation> result =
                invitationService.getAttendanceList(1);

        assertEquals(1, result.size());
        assertEquals(InvitationStatus.ACCEPTED,
                result.get(0).getStatus());

        verify(authenticationService).requireAdmin();
    }

    @Test
    void participantCanAcceptOwnInvitation() {
        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        when(invitationRepository.acceptInvitationIfCapacityAvailable(1))
                .thenReturn(true);

        assertTrue(invitationService.updateInvitationStatus(
                1, InvitationStatus.ACCEPTED));

        verify(invitationRepository)
                .acceptInvitationIfCapacityAvailable(1);
    }

    @Test
    void participantCanDeclineOwnInvitation() {
        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        when(invitationRepository.updateStatus(
                1, InvitationStatus.DECLINED))
                .thenReturn(true);

        assertTrue(invitationService.updateInvitationStatus(
                1, InvitationStatus.DECLINED));
    }

    @Test
    void participantCannotAcceptAnotherParticipantsInvitation() {
        User anotherParticipant = new User(
                3, "another", "hash",
                UserRole.PARTICIPANT, 20L
        );

        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.getCurrentUser())
                .thenReturn(anotherParticipant);

        assertThrows(AuthenticationException.class,
                () -> invitationService.updateInvitationStatus(
                        1, InvitationStatus.ACCEPTED));
    }

    @Test
    void participantCannotSetPendingStatus() {
        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        assertThrows(AuthenticationException.class,
                () -> invitationService.updateInvitationStatus(
                        1, InvitationStatus.PENDING));
    }

    @Test
    void updateInvitationRejectsMissingInvitation() {
        when(invitationRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> invitationService.updateInvitationStatus(
                        99, InvitationStatus.ACCEPTED));
    }

    @Test
    void updateInvitationRejectsNonPendingInvitation() {
        invitation.setStatus(InvitationStatus.ACCEPTED);

        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.getCurrentUser())
                .thenReturn(participantUser);

        assertThrows(IllegalArgumentException.class,
                () -> invitationService.updateInvitationStatus(
                        1, InvitationStatus.DECLINED));
    }

    @Test
    void adminCanUpdateInvitationStatus() {
        when(invitationRepository.findById(1))
                .thenReturn(Optional.of(invitation));

        when(authenticationService.getCurrentUser())
                .thenReturn(admin);

        when(invitationRepository.updateStatus(
                1, InvitationStatus.DECLINED))
                .thenReturn(true);

        assertTrue(invitationService.updateInvitationStatus(
                1, InvitationStatus.DECLINED));

        verify(authenticationService).requireAdmin();
    }

    @Test
    void deleteInvitationRequiresAdmin() {
        when(invitationRepository.delete(1)).thenReturn(true);

        assertTrue(invitationService.deleteInvitation(1));

        verify(authenticationService).requireAdmin();
    }
}
