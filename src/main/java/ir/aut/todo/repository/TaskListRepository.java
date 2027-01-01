package ir.aut.todo.repository;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import java.util.List;
import java.util.Optional;

/** Stores lists; the caller checks ownership, business uniqueness and containment rules. */
public interface TaskListRepository {
    /**
     * Returns the list for this identifier, or empty when absent.
     * @throws DataAccessException if the lookup cannot be completed
     */
    Optional<TaskList> findById(long id);

    /**
     * Returns an identifier-ordered snapshot of this owner's lists, possibly empty.
     * @throws DataAccessException if the query cannot be completed
     */
    List<TaskList> findByOwner(long ownerId);

    /**
     * Inserts a list with a fresh identifier for the supplied owner and validated name.
     * @throws DataAccessException if the insert fails, without storing a new list
     */
    TaskList create(long ownerId, ListName name);

    /**
     * Removes the identified list after the caller verifies it is empty.
     * @throws DataAccessException if there is no such list or the removal fails
     */
    void delete(long id);
}
