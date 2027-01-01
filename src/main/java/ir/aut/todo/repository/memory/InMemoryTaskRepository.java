package ir.aut.todo.repository.memory;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.TaskRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(long listId) {
        return tasks.values().stream().filter(task -> task.listId() == listId).toList();
    }

    @Override
    public Task create(long listId, TaskTitle title, Priority priority, LocalDate dueDate) {
        Task task = new Task(nextId, listId, title, priority, dueDate, false);
        tasks.put(task.id(), task);
        nextId++;
        return task;
    }

    @Override
    public void save(Task task) {
        Task original = tasks.get(task.id());
        if (original == null || original.listId() != task.listId()) {
            throw new DataAccessException("Cannot replace a missing task or change its list");
        }
        tasks.put(task.id(), task);
    }

    @Override
    public void delete(long id) {
        if (tasks.remove(id) == null) {
            throw new DataAccessException("Cannot remove a missing task");
        }
    }
}
