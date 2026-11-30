package app.management.event.repository;

import app.management.event.database.DatabaseConnection;
import app.management.event.exception.DatabaseException;
import app.management.event.model.User;
import app.management.event.model.UserRole;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    private static final String SELECT_COLUMNS = """
            SELECT id, username, password_hash, role, participant_id
            FROM users
            """;

    @Override
    public User create(User user) {

        user.validate();

        String sql = """
                INSERT INTO users
                (username, password_hash, role, participant_id)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                         sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRole().name());

            if (user.getParticipantId() == null) {
                statement.setNull(4, Types.BIGINT);
            } else {
                statement.setLong(4, user.getParticipantId());
            }

            statement.executeUpdate();

            try (
                    ResultSet keys = statement.getGeneratedKeys()
            ) {

                if (keys.next()) {
                    return findById(keys.getLong(1)).orElseThrow(() ->
                                    new DatabaseException("Created user not found."));
                }
            }

            throw new DatabaseException("Could not retrieve generated user ID.");

        } catch (SQLException e) {
            throw new DatabaseException("Could not create user.", e);
        }
    }

    @Override
    public Optional<User> findById(long id) {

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
                    return Optional.of(mapUser(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException("Could not find user.", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {

        String sql = SELECT_COLUMNS + " WHERE username = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);

            try (
                    ResultSet result = statement.executeQuery()
            ) {
                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException("Could not find user by username.", e);
        }
    }

    @Override
    public List<User> findAll() {
        return executeUserQuery(SELECT_COLUMNS + " ORDER BY username");
    }

    @Override
    public List<User> findByRole(UserRole role) {

        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }

        String sql = SELECT_COLUMNS + " WHERE role = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, role.name());

            return executeUserQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve users by role.", e);
        }
    }

    @Override
    public boolean update(User user) {

        user.validate();

        String sql = """
                UPDATE users
                SET username = ?,
                    password_hash = ?,
                    role = ?,
                    participant_id = ?
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRole().name());

            if (user.getParticipantId() == null) {
                statement.setNull(4, Types.BIGINT);
            } else {
                statement.setLong(4, user.getParticipantId());
            }

            statement.setLong(5, user.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not update user.", e);
        }
    }

    @Override
    public boolean delete(long id) {

        String sql = "DELETE FROM users WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete user.", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    /**
     * Executes a query that retrieves multiple users.
     */
    private List<User> executeUserQuery(String sql) {

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            return executeUserQuery(statement);

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve users.", e);
        }
    }

    /**
     * Processes the result of a prepared statement.
     */
    private List<User> executeUserQuery(PreparedStatement statement) throws SQLException {

        List<User> users = new ArrayList<>();

        try (
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                users.add(mapUser(result));
            }
        }

        return users;
    }

    /**
     * Maps a database record to a User object.
     */
    private User mapUser(ResultSet result) throws SQLException {

        long id = result.getLong("id");
        String username = result.getString("username");
        String passwordHash = result.getString("password_hash");
        UserRole role = UserRole.valueOf(result.getString("role"));

        long participantId = result.getLong("participant_id");
        Long linkedParticipantId = result.wasNull() ? null : participantId;

        return new User(
                id,
                username,
                passwordHash,
                role,
                linkedParticipantId
        );
    }
}
