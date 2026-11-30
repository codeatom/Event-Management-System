package app.management.event.service;

import app.management.event.exception.*;
import app.management.event.model.*;

import app.management.event.repository.EventRepository;
import app.management.event.repository.InvitationRepository;
import app.management.event.repository.ParticipantRepository;

import java.util.List;
import java.util.Optional;

public class InvitationServiceImpl implements InvitationService {

    private final InvitationRepository invitationRepository;
    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final AuthenticationService authenticationService;

    public InvitationServiceImpl(
            InvitationRepository invitationRepository,
            EventRepository eventRepository,
            ParticipantRepository participantRepository,
            AuthenticationService authenticationService) {

        this.invitationRepository = invitationRepository;
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
        this.authenticationService = authenticationService;
    }

    @Override
    public Invitation inviteParticipant(long eventId, long participantId) {

        authenticationService.requireAdmin();

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventValidationException("Event not found."));

        if (event.getStatus() != EventStatus.UPCOMING) {
            throw new EventValidationException("Only upcoming events can receive invitations.");
        }

        if (!event.isUpcoming()) {
            throw new EventValidationException("Cannot invite participants to a started event.");
        }

        Participant participant = participantRepository.findById(participantId)
                        .orElseThrow(() -> new IllegalArgumentException("Participant not found."));

        if (invitationRepository.existsByEventAndParticipant(eventId, participantId)) {
            throw new DuplicateInvitationException("Participant has already been invited.");
        }

        Invitation invitation = new Invitation(
                0,
                event,
                participant,
                InvitationStatus.PENDING,
                java.time.LocalDateTime.now()
        );

        return invitationRepository.create(invitation);
    }

    @Override
    public Optional<Invitation> findById(long id) {

        Optional<Invitation> invitation = invitationRepository.findById(id);

        if (authenticationService.isAuthenticated() &&
                authenticationService.getCurrentUser().getRole() == UserRole.PARTICIPANT) {

            invitation.ifPresent(this::verifyParticipantOwnership);
        }

        return invitation;
    }

    @Override
    public List<Invitation> findAll() {

        authenticationService.requireAdmin();

        return invitationRepository.findAll();
    }

    @Override
    public List<Invitation> getInvitationsForEvent(long eventId) {

        authenticationService.requireAdmin();

        return invitationRepository.findByEventId(eventId);
    }

    @Override
    public List<Invitation> getInvitationsForParticipant(long participantId) {

        User user = authenticationService.getCurrentUser();

        if (user.getRole() == UserRole.PARTICIPANT) {

            if (!Long.valueOf(participantId).equals(user.getParticipantId())) {
                throw new AuthenticationException("You cannot view another participant's invitations.");
            }

        } else {
            authenticationService.requireAdmin();
        }

        return invitationRepository.findByParticipantId(participantId);
    }

    @Override
    public List<Invitation> findByStatus(InvitationStatus status) {

        authenticationService.requireAdmin();

        return invitationRepository.findByStatus(status);
    }

    @Override
    public List<Invitation> getAttendanceList(long eventId) {

        authenticationService.requireAdmin();

        return invitationRepository.findAcceptedByEventId(eventId);
    }

    @Override
    public boolean updateInvitationStatus(
            long invitationId, InvitationStatus status) {

        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found."));

        User user = authenticationService.getCurrentUser();

        if (user.getRole() == UserRole.PARTICIPANT) {

            verifyParticipantOwnership(invitation);

            if (status != InvitationStatus.ACCEPTED && status != InvitationStatus.DECLINED) {
                throw new AuthenticationException("Participants can only accept or decline invitations.");
            }

        } else {
            authenticationService.requireAdmin();
        }

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Only pending invitations can be updated.");
        }

        if (status == InvitationStatus.ACCEPTED) {
            return invitationRepository
                    .acceptInvitationIfCapacityAvailable(invitationId);
        }

        return invitationRepository.updateStatus(invitationId, status);
    }

    @Override
    public boolean deleteInvitation(long invitationId) {

        authenticationService.requireAdmin();

        return invitationRepository.delete(invitationId);
    }

    /**
     * Ensures a participant can only access their own invitations.
     */
    private void verifyParticipantOwnership(Invitation invitation) {

        if (invitation == null) {
            return;
        }

        User user = authenticationService.getCurrentUser();

        if (user.getRole() == UserRole.PARTICIPANT
                && !Long.valueOf(invitation.getParticipant().getId()).equals(user.getParticipantId())) {
            throw new AuthenticationException("You cannot access another participant's invitation.");
        }
    }
}