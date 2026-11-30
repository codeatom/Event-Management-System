package app.management.event.repository;

import app.management.event.model.Invitation;
import app.management.event.model.InvitationStatus;

import java.util.List;
import java.util.Optional;

public interface InvitationRepository {

    Invitation create(Invitation invitation);

    Optional<Invitation> findById(long id);

    List<Invitation> findAll();

    List<Invitation> findByEventId(long eventId);

    List<Invitation> findByParticipantId(long participantId);

    List<Invitation> findByStatus(InvitationStatus status);

    List<Invitation> findAcceptedByEventId(long eventId);

    boolean update(Invitation invitation);

    boolean delete(long id);

    boolean existsByEventAndParticipant(long eventId, long participantId);

    int countAcceptedByEventId(long eventId);

    boolean acceptInvitationIfCapacityAvailable(long invitationId);

    boolean updateStatus(long id, InvitationStatus status);
}