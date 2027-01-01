package ir.aut.todo;

import ir.aut.todo.cli.TodoCli;
import ir.aut.todo.service.Session;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.service.AccountService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.TaskService;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public final class Main {
    private Main() { }

    public static void main(String[] args) throws IOException {
        run(new InputStreamReader(System.in, StandardCharsets.UTF_8),
                new OutputStreamWriter(System.out, StandardCharsets.UTF_8), Clock.systemDefaultZone());
    }

    static void run(Reader input, Writer output, Clock clock) throws IOException {
        Session session = new Session();
        UserRepository users = new InMemoryUserRepository();
        TaskListRepository lists = new InMemoryTaskListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        AccountService accounts = new AccountService(users, session);
        ListService listService = new ListService(lists, tasks, session);
        TaskService taskService = new TaskService(lists, tasks, session, clock);
        new TodoCli(accounts, listService, taskService, input, output).run();
    }
}
