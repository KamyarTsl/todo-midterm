package ir.aut.todo.repository;

import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.util.Optional;

/** Stores accounts; a data access failure is reported with DataAccessException. */
public interface UserRepository {
    /**
     * Returns the account for the already normalized username, or empty if it does not exist.
     * @throws DataAccessException if the lookup cannot be completed
     */
    Optional<User> findByUsername(Username username);

    /**
     * Inserts an available username with its derived password hash and returns the new account
     * with a fresh identifier. An exception leaves the repository unchanged.
     * @throws DataAccessException if the name already exists or the insert fails
     */
    User create(Username username, String passwordHash);
}
