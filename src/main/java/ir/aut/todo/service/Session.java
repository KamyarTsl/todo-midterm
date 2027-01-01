package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;

public final class Session {
    private Long userId;

    public boolean isSignedIn() {
        return userId != null;
    }

    long requireUser() {
        if (userId == null) {
            throw new DomainException("ابتدا وارد حساب شوید.");
        }
        return userId;
    }

    void signIn(long id) {
        userId = id;
    }

    void signOut() {
        userId = null;
    }
}
