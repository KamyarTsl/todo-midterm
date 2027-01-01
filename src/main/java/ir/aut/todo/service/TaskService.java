package ir.aut.todo.service;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TaskService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;

    public TaskService(TaskListRepository lists, TaskRepository tasks, Session session,
                       Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        OwnedLists.find(lists, listId, session.requireUser());
        TaskTitle title = new TaskTitle(rawTitle);
        Task.validateDueDate(dueDate, LocalDate.now(clock));
        return tasks.create(listId, title, priority, dueDate);
    }

    public List<Task> tasks(long listId) {
        OwnedLists.find(lists, listId, session.requireUser());
        return tasks.findByList(listId);
    }

    public Task task(long id) {
        long owner = session.requireUser();
        Task task = tasks.findById(id).orElseThrow(OwnedLists::notFound);
        OwnedLists.find(lists, task.listId(), owner);
        return task;
    }

    public Task editableTask(long id) {
        Task original = task(id);
        original.requireOpen();
        return original;
    }

    public Task editTask(long id, String rawTitle, Priority priority, LocalDate dueDate,
                         boolean changeDueDate) {
        Task original = editableTask(id);
        Task modified = original.revise(new TaskTitle(rawTitle), priority, dueDate,
                changeDueDate, LocalDate.now(clock));
        tasks.save(modified);
        return modified;
    }

    public Task changeStatus(long id, boolean completed) {
        Task modified = task(id).withStatus(completed);
        tasks.save(modified);
        return modified;
    }

    public void deleteTask(long id) {
        task(id);
        tasks.delete(id);
    }

    public List<OverdueTask> overdueTasks() {
        long owner = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        List<OverdueTask> overdue = new ArrayList<>();
        for (TaskList list : lists.findByOwner(owner)) {
            for (Task task : tasks.findByList(list.id())) {
                if (task.isOverdue(today)) {
                    overdue.add(new OverdueTask(task, list.name().value()));
                }
            }
        }
        overdue.sort(Comparator.comparing((OverdueTask row) -> row.task().dueDate())
                .thenComparingLong(row -> row.task().id()));
        return List.copyOf(overdue);
    }
}
