package app.management.event.repository;

import app.management.event.database.DatabaseConnection;
import app.management.event.exception.DatabaseException;
import app.management.event.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParticipantRepositoryImpl
        implements ParticipantRepository {

    private static final String SELECT_COLUMNS = """
            SELECT id, participant_type, name, email,
                   phone, representative_name
            FROM participants
            """;

    @Override
    public Participant create(Participant participant) {

        String sql = """
                INSERT INTO participants
                (participant_type, name, email, phone,
                 representative_name)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setString(1, participant.getParticipantType());
            statement.setString(2, participant.getName());
            statement.setString(3, participant.getEmail());
            statement.setString(4, participant.getPhone());

            if (participant instanceof Organization organization) {
                statement.setString(5, organization.getRepresentativeName());
            } else {
                statement.setNull(5, Types.VARCHAR);
            }

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getLong(1)).orElseThrow(() ->
                            new DatabaseException("Created participant could not be retrieved."));
                }
            }

            throw new DatabaseException("Could not retrieve generated participant ID.");

        } catch (SQLException e) {
            throw new DatabaseException("Could not create participant.", e);
        }
    }

    @Override
    public Optional<Participant> findById(long id) {

        String sql = SELECT_COLUMNS + " WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (
                    ResultSet result = statement.executeQuery()
            ) {

                if (result.next()) {
                    return Optional.of(mapParticipant(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException("Could not find participant.", e);
        }
    }

    @Override
    public List<Participant> findAll() {

        String sql = SELECT_COLUMNS + " ORDER BY name";

        List<Participant> participants = new ArrayList<>();

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                participants.add(mapParticipant(result));
            }

            return participants;

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve participants.", e);
        }
    }

    @Override
    public Optional<Participant> findByEmail(String email) {

        String sql = SELECT_COLUMNS + " WHERE email = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            try (
                    ResultSet result = statement.executeQuery()
            ) {

                if (result.next()) {
                    return Optional.of(mapParticipant(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException("Could not find participant by email.", e);
        }
    }

    @Override
    public boolean update(Participant participant) {

        String sql = """
                UPDATE participants
                SET name = ?, email = ?, phone = ?,
                    representative_name = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, participant.getName());
            statement.setString(2, participant.getEmail());
            statement.setString(3, participant.getPhone());

            if (participant instanceof Organization organization) {
                statement.setString(4, organization.getRepresentativeName());
            } else {
                statement.setNull(4, Types.VARCHAR);
            }

            statement.setLong(5, participant.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not update participant.", e);
        }
    }

    @Override
    public boolean delete(long id) {

        String sql = "DELETE FROM participants WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete participant.", e);
        }
    }

    /**
     * Converts a database record into the appropriate subclass.
     */
    private Participant mapParticipant(ResultSet result) throws SQLException {

        long id = result.getLong("id");
        String type = result.getString("participant_type");
        String name = result.getString("name");
        String email = result.getString("email");
        String phone = result.getString("phone");
        String representativeName = result.getString("representative_name");

        if ("ORGANIZATION".equals(type)) {
            return new Organization(
                    id,
                    name,
                    email,
                    phone,
                    representativeName
            );
        }

        return new Individual(id, name, email, phone);
    }
}