package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.util.List;

public final class ListService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Session session;

    public ListService(TaskListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public TaskList createList(String rawName) {
        long owner = session.requireUser();
        ListName name = new ListName(rawName);
        if (lists.findByOwner(owner).stream().anyMatch(list -> list.name().equals(name))) {
            throw new DomainException("نام فهرست تکراری است.");
        }
        return lists.create(owner, name);
    }

    public List<ListSummary> lists() {
        long owner = session.requireUser();
        return lists.findByOwner(owner).stream()
                .map(list -> new ListSummary(list.id(), list.name().value(), tasks.findByList(list.id())
                        .stream().filter(task -> !task.completed()).count()))
                .toList();
    }

    public void deleteList(long id) {
        list(id);
        if (!tasks.findByList(id).isEmpty()) {
            throw new DomainException("فهرست خالی نیست.");
        }
        lists.delete(id);
    }

    public TaskList list(long id) {
        return OwnedLists.find(lists, id, session.requireUser());
    }
}
