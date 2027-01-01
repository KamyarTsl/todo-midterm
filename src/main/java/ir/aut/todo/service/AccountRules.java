package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;

final class AccountRules {
    private AccountRules() { }

    static void validatePassword(String password) {
        if (password == null || password.isBlank()
                || password.codePointCount(0, password.length()) < 8) {
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه باشد.");
        }
    }
}
