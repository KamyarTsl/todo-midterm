package ir.aut.todo;

import ir.aut.todo.cli.TodoCli;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TodoService;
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
        TodoService service = new TodoService(session, clock);
        new TodoCli(service, input, output).run();
    }
}
