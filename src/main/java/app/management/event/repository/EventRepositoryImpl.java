package app.management.event.repository;

import app.management.event.database.DatabaseConnection;
import app.management.event.exception.DatabaseException;
import app.management.event.model.Event;
import app.management.event.model.EventStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventRepositoryImpl implements EventRepository {

    private static final String SELECT_COLUMNS = """
            SELECT id, title, description, start_time, end_time,
                   location, capacity, status, created_by
            FROM events
            """;

    @Override
    public Event create(Event event) {

        String sql = """
                INSERT INTO events
                (title, description, start_time, end_time,
                 location, capacity, status, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            setEventParameters(statement, event);

            statement.executeUpdate();

            try (
                    ResultSet keys = statement.getGeneratedKeys()
            ) {

                if (keys.next()) {
                    return findById(keys.getLong(1))
                            .orElseThrow(() -> new DatabaseException("Created event not found."));
                }
            }

            throw new DatabaseException("Could not retrieve generated event ID.");

        } catch (SQLException e) {
            throw new DatabaseException("Could not create event.", e);
        }
    }

    @Override
    public Optional<Event> findById(long id) {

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
                    return Optional.of(mapEvent(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException("Could not find event.", e);
        }
    }

    @Override
    public List<Event> findAll() {
        String sql = SELECT_COLUMNS + " ORDER BY start_time";

        return executeEventQuery(sql);
    }

    @Override
    public List<Event> findUpcomingEvents() {

        String sql = SELECT_COLUMNS + """
                WHERE status = 'UPCOMING'
                AND start_time > NOW()
                ORDER BY start_time
                """;

        return executeEventQuery(sql);
    }

    @Override
    public List<Event> findByStatus(EventStatus status) {

        String sql = SELECT_COLUMNS + """
                WHERE status = ?
                ORDER BY start_time
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status.name());

            return executeEventQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve events by status.", e);
        }
    }

    @Override
    public boolean update(Event event) {

        String sql = """
                UPDATE events
                SET title = ?, description = ?, start_time = ?,
                    end_time = ?, location = ?, capacity = ?,
                    status = ?
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, event.getTitle());
            statement.setString(2, event.getDescription());
            statement.setTimestamp(3, Timestamp.valueOf(event.getStartTime()));
            statement.setTimestamp(4, Timestamp.valueOf(event.getEndTime()));
            statement.setString(5, event.getLocation());
            statement.setInt(6, event.getCapacity());
            statement.setString(7, event.getStatus().name());
            statement.setLong(8, event.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not update event.", e);
        }
    }

    @Override
    public boolean delete(long id) {

        String sql = "DELETE FROM events WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete event.", e);
        }
    }

    private List<Event> executeEventQuery(String sql) {

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            return executeEventQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve events.", e);
        }
    }

    private List<Event> executeEventQuery(PreparedStatement statement) throws SQLException {

        List<Event> events = new ArrayList<>();

        try (
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                events.add(mapEvent(result));
            }
        }

        return events;
    }

    private Event mapEvent(ResultSet result) throws SQLException {

        return new Event(
                result.getLong("id"),
                result.getString("title"),
                result.getString("description"),
                result.getTimestamp("start_time").toLocalDateTime(),
                result.getTimestamp("end_time").toLocalDateTime(),
                result.getString("location"),
                result.getInt("capacity"),
                EventStatus.valueOf(result.getString("status")),
                result.getLong("created_by")
        );
    }

    private void setEventParameters(PreparedStatement statement, Event event) throws SQLException {

        statement.setString(1, event.getTitle());
        statement.setString(2, event.getDescription());
        statement.setTimestamp(
                3, Timestamp.valueOf(event.getStartTime()));
        statement.setTimestamp(
                4, Timestamp.valueOf(event.getEndTime()));
        statement.setString(5, event.getLocation());
        statement.setInt(6, event.getCapacity());
        statement.setString(7, event.getStatus().name());
        statement.setLong(8, event.getCreatedBy());
    }
}