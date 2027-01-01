package ir.aut.todo.repository.memory;

import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<Username, User> users = new HashMap<>();
    private long nextId = 1;

    @Override
    public Optional<User> findByUsername(Username username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public User create(Username username, String passwordHash) {
        User user = new User(nextId, username, passwordHash);
        if (users.putIfAbsent(username, user) != null) {
            throw new DataAccessException("Cannot insert an existing username");
        }
        nextId++;
        return user;
    }
}
