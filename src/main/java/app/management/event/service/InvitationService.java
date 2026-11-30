package app.management.event.service;

import app.management.event.model.Invitation;
import app.management.event.model.InvitationStatus;

import java.util.List;
import java.util.Optional;

public interface InvitationService {

    Invitation inviteParticipant(long eventId, long participantId);

    Optional<Invitation> findById(long id);

    List<Invitation> findAll();

    List<Invitation> getInvitationsForEvent(long eventId);

    List<Invitation> getInvitationsForParticipant(long participantId);

    List<Invitation> findByStatus(InvitationStatus status);

    List<Invitation> getAttendanceList(long eventId);

    boolean updateInvitationStatus(long invitationId, InvitationStatus status);

    boolean deleteInvitation(long invitationId);
}