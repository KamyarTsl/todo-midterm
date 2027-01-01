package ir.aut.todo.repository.memory;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.TaskListRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<TaskList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwner(long ownerId) {
        return lists.values().stream().filter(list -> list.ownerId() == ownerId).toList();
    }

    @Override
    public TaskList create(long ownerId, ListName name) {
        TaskList list = new TaskList(nextId, ownerId, name);
        lists.put(list.id(), list);
        nextId++;
        return list;
    }

    @Override
    public void delete(long id) {
        if (lists.remove(id) == null) {
            throw new DataAccessException("Cannot remove a missing list");
        }
    }
}
