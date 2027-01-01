package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.UserRepository;

public final class AccountService {
    private final UserRepository users;
    private final Session session;
    private final PasswordHasher hasher = new PasswordHasher();

    public AccountService(UserRepository users, Session session) {
        this.users = users;
        this.session = session;
    }

    public boolean isSignedIn() {
        return session.isSignedIn();
    }

    public void register(String rawUsername, String password) {
        Username username = new Username(rawUsername);
        AccountRules.validatePassword(password);
        if (users.findByUsername(username).isPresent()) {
            throw new DomainException("نام کاربری تکراری است.");
        }
        users.create(username, hasher.hash(password));
    }

    public void login(String rawUsername, String password) {
        String value = rawUsername == null ? "" : rawUsername.strip();
        if (value.isEmpty() || password == null) {
            throw invalidCredentials();
        }
        User user = users.findByUsername(new Username(value)).orElseThrow(this::invalidCredentials);
        if (!hasher.matches(password, user.passwordHash())) {
            throw invalidCredentials();
        }
        session.signIn(user.id());
    }

    public void logout() {
        session.requireUser();
        session.signOut();
    }

    private DomainException invalidCredentials() {
        return new DomainException("نام کاربری یا رمز عبور نادرست است.");
    }
}
