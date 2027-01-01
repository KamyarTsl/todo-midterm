package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TodoService {
    private final Session session;
    private final Clock clock;
    private final PasswordHasher hasher = new PasswordHasher();
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextUserId = 1;
    private long nextListId = 1;
    private long nextTaskId = 1;

    public TodoService(Session session, Clock clock) {
        this.session = session;
        this.clock = clock;
    }

    public boolean isSignedIn() {
        return session.isSignedIn();
    }

    public void register(String rawUsername, String password) {
        Username username = new Username(rawUsername);
        AccountRules.validatePassword(password);
        if (users.values().stream().anyMatch(user -> user.username().equals(username))) {
            throw new DomainException("نام کاربری تکراری است.");
        }
        String passwordHash = hasher.hash(password);
        User user = new User(nextUserId++, username, passwordHash);
        users.put(user.id(), user);
    }

    public void login(String rawUsername, String password) {
        String value = rawUsername == null ? "" : rawUsername.strip();
        User user = users.values().stream()
                .filter(candidate -> candidate.username().value().equals(value))
                .findFirst().orElse(null);
        if (user == null || password == null || !hasher.matches(password, user.passwordHash())) {
            throw new DomainException("نام کاربری یا رمز عبور نادرست است.");
        }
        session.signIn(user.id());
    }

    public void logout() {
        session.requireUser();
        session.signOut();
    }

    public TaskList createList(String rawName) {
        long owner = session.requireUser();
        ListName name = new ListName(rawName);
        if (ownLists(owner).stream().anyMatch(list -> list.name().equals(name))) {
            throw new DomainException("نام فهرست تکراری است.");
        }
        TaskList list = new TaskList(nextListId++, owner, name);
        lists.put(list.id(), list);
        return list;
    }

    public List<ListSummary> lists() {
        long owner = session.requireUser();
        return ownLists(owner).stream()
                .map(list -> new ListSummary(list.id(), list.name().value(), tasksOf(list.id())
                        .stream().filter(task -> !task.completed()).count()))
                .toList();
    }

    public void deleteList(long id) {
        ownList(id);
        if (!tasksOf(id).isEmpty()) {
            throw new DomainException("فهرست خالی نیست.");
        }
        lists.remove(id);
    }

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        ownList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        Task.validateDueDate(dueDate, LocalDate.now(clock));
        Task task = new Task(nextTaskId++, listId, title, priority, dueDate, false);
        tasks.put(task.id(), task);
        return task;
    }

    public TaskList list(long id) {
        return ownList(id);
    }

    public List<Task> tasks(long listId) {
        ownList(listId);
        return tasksOf(listId);
    }

    public Task task(long id) {
        long owner = session.requireUser();
        Task task = tasks.get(id);
        TaskList list = task == null ? null : lists.get(task.listId());
        if (list == null || list.ownerId() != owner) {
            throw new DomainException("مورد یافت نشد");
        }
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
        Task modified = original.revise(new TaskTitle(rawTitle), priority, dueDate, changeDueDate, LocalDate.now(clock));
        tasks.put(id, modified);
        return modified;
    }

    public Task changeStatus(long id, boolean completed) {
        Task modified = task(id).withStatus(completed);
        tasks.put(id, modified);
        return modified;
    }

    public void deleteTask(long id) {
        task(id);
        tasks.remove(id);
    }

    public List<OverdueTask> overdueTasks() {
        long owner = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        List<OverdueTask> overdue = new ArrayList<>();
        for (TaskList list : ownLists(owner)) {
            for (Task task : tasksOf(list.id())) {
                if (task.isOverdue(today)) {
                    overdue.add(new OverdueTask(task, list.name().value()));
                }
            }
        }
        overdue.sort(Comparator.comparing((OverdueTask row) -> row.task().dueDate())
                .thenComparingLong(row -> row.task().id()));
        return List.copyOf(overdue);
    }

    private TaskList ownList(long id) {
        long owner = session.requireUser();
        TaskList list = lists.get(id);
        if (list == null || list.ownerId() != owner) {
            throw new DomainException("مورد یافت نشد");
        }
        return list;
    }

    private List<TaskList> ownLists(long owner) {
        return lists.values().stream().filter(list -> list.ownerId() == owner).toList();
    }

    private List<Task> tasksOf(long listId) {
        return tasks.values().stream().filter(task -> task.listId() == listId).toList();
    }
}
