package ir.aut.todo.model;

final class Names {
    private Names() { }

    static String normalize(String raw, int limit, String error) {
        String value = raw == null ? "" : raw.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > limit) {
            throw new DomainException(error);
        }
        return value;
    }
}
