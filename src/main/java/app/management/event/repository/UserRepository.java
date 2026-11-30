package app.management.event.repository;

import app.management.event.model.User;
import app.management.event.model.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User create(User user);

    Optional<User> findById(long id);

    Optional<User> findByUsername(String username);

    List<User> findAll();

    List<User> findByRole(UserRole role);

    boolean update(User user);

    boolean delete(long id);

    boolean existsByUsername(String username);
}
