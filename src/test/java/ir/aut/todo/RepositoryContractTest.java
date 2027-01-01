package ir.aut.todo;

import ir.aut.todo.cli.TodoCli;
import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.service.AccountService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskService;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

public final class RepositoryContractTest {
    private RepositoryContractTest() { }

    public static void main(String[] args) throws Exception {
        UserRepository users = new InMemoryUserRepository();
        InMemoryTaskListRepository lists = new InMemoryTaskListRepository();
        InMemoryTaskRepository tasks = new InMemoryTaskRepository();
        Session session = new Session();
        AccountService accounts = new AccountService(users, session);
        ListService listService = new ListService(lists, tasks, session);
        TaskService taskService = new TaskService(lists, tasks, session, Clock.systemUTC());

        require(users.findByUsername(new Username("missing")).isEmpty(), "missing user");
        require(lists.findById(99).isEmpty(), "missing list");
        require(tasks.findById(99).isEmpty(), "missing task");
        require(lists.findByOwner(99).isEmpty(), "empty owner query");
        require(tasks.findByList(99).isEmpty(), "empty list query");

        String password = "Strong789";
        accounts.register("alice", password);
        accounts.register("bob", password);
        User alice = users.findByUsername(new Username("alice")).orElseThrow();
        User bob = users.findByUsername(new Username("bob")).orElseThrow();
        require(!alice.passwordHash().equals(password), "plaintext password stored");
        require(!alice.passwordHash().equals(bob.passwordHash()), "identical salt/hash");
        expect(DataAccessException.class, () -> users.create(alice.username(), "replacement"));
        require(users.findByUsername(alice.username()).orElseThrow().equals(alice),
                "duplicate changed stored account");

        accounts.login("alice", password);
        TaskList list = listService.createList("Work");
        require(lists.findByOwner(bob.id()).isEmpty(), "owner filter");
        Task task = taskService.addTask(list.id(), "One", Priority.MEDIUM, null);
        require(tasks.findByList(list.id()).equals(List.of(task)), "list filter");
        expect(DataAccessException.class, () -> tasks.save(new Task(task.id(), 900, task.title(),
                task.priority(), null, false)));
        require(tasks.findById(task.id()).orElseThrow().equals(task), "failed update mutated data");

        expect(DomainException.class, () -> listService.list(99));
        TaskListRepository unavailable = new UnavailableLists();
        ListService failingLists = new ListService(unavailable, tasks, session);
        TaskService failingTasks = new TaskService(unavailable, tasks, session, Clock.systemUTC());
        expect(DataAccessException.class, () -> failingLists.list(list.id()));
        expect(DataAccessException.class, () -> failingTasks.task(task.id()));

        StringWriter output = new StringWriter();
        new TodoCli(accounts, failingLists, failingTasks, new StringReader("8\n1\n0\n"), output).run();
        require(output.toString().contains("خطا در دسترسی به داده‌ها."), "missing access error");
        require(!output.toString().contains("مورد یافت نشد"), "access error treated as missing");
        require(!output.toString().contains("simulated"), "access error leaked internal message");
        System.out.println("PASS repository contracts, password storage and CLI access failure");
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException failure) {
            require(type.isInstance(failure), "expected " + type + ", got " + failure);
            return;
        }
        throw new AssertionError("expected " + type.getSimpleName());
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class UnavailableLists implements TaskListRepository {
        @Override public Optional<TaskList> findById(long id) { throw failure(); }
        @Override public List<TaskList> findByOwner(long ownerId) { throw failure(); }
        @Override public TaskList create(long ownerId, ListName name) { throw failure(); }
        @Override public void delete(long id) { throw failure(); }

        private DataAccessException failure() {
            return new DataAccessException("simulated repository failure");
        }
    }
}
