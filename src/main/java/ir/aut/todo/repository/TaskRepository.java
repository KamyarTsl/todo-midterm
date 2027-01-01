package ir.aut.todo.repository;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskTitle;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Stores tasks; the caller checks the owning list and business rules. */
public interface TaskRepository {
    /**
     * Returns the task for this identifier, or empty when absent.
     * @throws DataAccessException if the lookup cannot be completed
     */
    Optional<Task> findById(long id);

    /**
     * Returns an identifier-ordered snapshot of the tasks in the list, possibly empty.
     * @throws DataAccessException if the query cannot be completed
     */
    List<Task> findByList(long listId);

    /**
     * Inserts an open task with a fresh identifier. A null due date means no deadline.
     * The caller supplies a valid list, title, priority and optional date.
     * @throws DataAccessException if the insert fails, without storing a new task
     */
    Task create(long listId, TaskTitle title, Priority priority, LocalDate dueDate);

    /**
     * Replaces one existing task with the same identifier and list association.
     * @throws DataAccessException if the replacement fails, leaving the original unchanged
     */
    void save(Task task);

    /**
     * Removes the identified, previously authorized task.
     * @throws DataAccessException if there is no such task or the removal fails
     */
    void delete(long id);
}
