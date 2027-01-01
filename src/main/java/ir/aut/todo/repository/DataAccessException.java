package ir.aut.todo.repository;

/** A repository could not complete a data operation. Absence is a normal query result. */
public final class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }
}
