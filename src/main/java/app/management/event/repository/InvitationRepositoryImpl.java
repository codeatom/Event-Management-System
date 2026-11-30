package app.management.event.repository;

import app.management.event.database.DatabaseConnection;
import app.management.event.exception.*;

import app.management.event.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvitationRepositoryImpl implements InvitationRepository {

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;

    public InvitationRepositoryImpl(EventRepository eventRepository,
                                    ParticipantRepository participantRepository) {

        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
    }

    @Override
    public Invitation create(Invitation invitation) {

        String sql = """
                INSERT INTO invitations
                (event_id, participant_id, status)
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setLong(1, invitation.getEvent().getId());
            statement.setLong(2, invitation.getParticipant().getId());
            statement.setString(3, invitation.getStatus().name());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getLong(1))
                            .orElseThrow(() -> new DatabaseException("Created invitation not found."));
                }
            }

            throw new DatabaseException("Could not retrieve invitation ID.");

        } catch (SQLIntegrityConstraintViolationException e) {

            if (existsByEventAndParticipant(invitation.getEvent().getId(),
                    invitation.getParticipant().getId())) {

                throw new DuplicateInvitationException("This participant has already been invited.");
            }

            throw new DatabaseException("Could not create invitation.", e);

        } catch (SQLException e) {
            throw new DatabaseException("Could not create invitation.", e);
        }
    }

    @Override
    public Optional<Invitation> findById(long id) {

        String sql = "SELECT * FROM invitations WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (
                    ResultSet result = statement.executeQuery()
            ) {

                if (result.next()) {
                    return Optional.of(mapInvitation(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not find invitation.", e);
        }
    }

    @Override
    public List<Invitation> findAll() {
        return executeInvitationQuery("SELECT * FROM invitations ORDER BY invited_at DESC");
    }

    @Override
    public List<Invitation> findByEventId(long eventId) {

        String sql = """
                SELECT * FROM invitations
                WHERE event_id = ?
                ORDER BY invited_at DESC
                """;

        return executeInvitationQuery(sql, eventId);
    }

    @Override
    public List<Invitation> findByParticipantId(long participantId) {

        String sql = """
                SELECT * FROM invitations
                WHERE participant_id = ?
                ORDER BY invited_at DESC
                """;

        return executeInvitationQuery(sql, participantId);
    }

    @Override
    public List<Invitation> findByStatus(InvitationStatus status) {

        String sql = """
                SELECT * FROM invitations
                WHERE status = ?
                ORDER BY invited_at DESC
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status.name());

            return executeInvitationQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve invitations by status.", e);
        }
    }

    @Override
    public List<Invitation> findAcceptedByEventId(long eventId) {

        String sql = """
                SELECT * FROM invitations
                WHERE event_id = ?
                AND status = 'ACCEPTED'
                ORDER BY invited_at
                """;

        return executeInvitationQuery(sql, eventId);
    }

    @Override
    public boolean update(Invitation invitation) {
        return updateStatus(invitation.getId(), invitation.getStatus());
    }

    @Override
    public boolean updateStatus(long id, InvitationStatus status) {

        String sql = """
                UPDATE invitations
                SET status = ?
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status.name());
            statement.setLong(2, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not update invitation status.", e);
        }
    }

    @Override
    public boolean delete(long id) {

        String sql = "DELETE FROM invitations WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete invitation.", e);
        }
    }

    @Override
    public boolean existsByEventAndParticipant(
            long eventId, long participantId) {

        String sql = """
                SELECT 1 FROM invitations
                WHERE event_id = ? AND participant_id = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, eventId);
            statement.setLong(2, participantId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not check invitation.", e);
        }
    }

    @Override
    public int countAcceptedByEventId(long eventId) {

        String sql = """
                SELECT COUNT(*) FROM invitations
                WHERE event_id = ?
                AND status = 'ACCEPTED'
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, eventId);

            try (
                    ResultSet result = statement.executeQuery()
            ) {

                if (result.next()) {
                    return result.getInt(1);
                }

                return 0;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not count accepted invitations.", e);
        }
    }

    /**
     * Atomically checks capacity and accepts an invitation.
     *
     * The event row is locked until the transaction completes.
     */
    @Override
    public boolean acceptInvitationIfCapacityAvailable(long invitationId) {

        String invitationSql = """
                SELECT event_id, status
                FROM invitations
                WHERE id = ?
                FOR UPDATE
                """;

        String eventSql = """
                SELECT capacity, status
                FROM events
                WHERE id = ?
                FOR UPDATE
                """;

        String countSql = """
                SELECT COUNT(*)
                FROM invitations
                WHERE event_id = ?
                AND status = 'ACCEPTED'
                """;

        String updateSql = """
                UPDATE invitations
                SET status = 'ACCEPTED'
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                long eventId;
                String invitationStatus;

                // Lock the invitation.
                try (
                        PreparedStatement statement = connection.prepareStatement(invitationSql)
                ) {

                    statement.setLong(1, invitationId);

                    try (
                            ResultSet result = statement.executeQuery()
                    ) {

                        if (!result.next()) {
                            throw new IllegalArgumentException("Invitation not found.");
                        }

                        eventId = result.getLong("event_id");
                        invitationStatus = result.getString("status");
                    }
                }

                // Already accepted: do not count it twice.
                if ("ACCEPTED".equals(invitationStatus)) {
                    connection.commit();return true;
                }

                if (!"PENDING".equals(invitationStatus)) {
                    throw new IllegalArgumentException("Only pending invitations can be accepted.");
                }

                // Lock the event row. Concurrent acceptances
                // for the same event must wait here.
                int capacity;

                try (PreparedStatement statement = connection.prepareStatement(eventSql)) {

                    statement.setLong(1, eventId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new IllegalArgumentException("Event not found.");
                        }

                        if (!"UPCOMING".equals(result.getString("status"))) {
                            throw new IllegalArgumentException("This event cannot accept invitations.");
                        }

                        capacity = result.getInt("capacity");
                    }
                }

                // Count accepted participants while holding
                // the event row lock.
                int acceptedCount;

                try (PreparedStatement statement = connection.prepareStatement(countSql)) {

                    statement.setLong(1, eventId);

                    try (
                            ResultSet result = statement.executeQuery()
                    ) {
                        result.next();
                        acceptedCount = result.getInt(1);
                    }
                }

                if (acceptedCount >= capacity) {
                    throw new CapacityExceededException("The event has reached its capacity.");
                }

                // Accept invitation.
                try (
                        PreparedStatement statement = connection.prepareStatement(updateSql)
                ) {

                    statement.setLong(1, invitationId);
                    statement.executeUpdate();
                }

                connection.commit();

                return true;

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }

        } catch (CapacityExceededException | IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseException("Could not accept invitation.", e);
        }
    }

    private List<Invitation> executeInvitationQuery(String sql) {

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            return executeInvitationQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve invitations.", e);
        }
    }

    private List<Invitation> executeInvitationQuery(String sql, long id) {

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            return executeInvitationQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve invitations.", e);
        }
    }

    private List<Invitation> executeInvitationQuery(PreparedStatement statement) throws SQLException {

        List<Invitation> invitations = new ArrayList<>();

        try (
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                invitations.add(mapInvitation(result));
            }
        }

        return invitations;
    }

    /**
     * Reconstructs the invitation and its related objects.
     */
    private Invitation mapInvitation(ResultSet result) throws SQLException {

        long id = result.getLong("id");
        long eventId = result.getLong("event_id");
        long participantId = result.getLong("participant_id");

        String status = result.getString("status");
        LocalDateTime invitedAt = result.getTimestamp("invited_at").toLocalDateTime();

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new DatabaseException("Event not found."));

        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new DatabaseException("Participant not found."));

        return new Invitation(
                id,
                event,
                participant,
                InvitationStatus.valueOf(status),
                invitedAt
        );
    }
}