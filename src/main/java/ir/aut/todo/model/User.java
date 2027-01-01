package ir.aut.todo.model;

import java.util.Objects;

public record User(long id, Username username, String passwordHash) {
    public User {
        Objects.requireNonNull(username);
        Objects.requireNonNull(passwordHash);
    }

    @Override
    public String toString() {
        return "User[id=" + id + ", username=" + username + "]";
    }
}
