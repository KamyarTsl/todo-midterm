package ir.aut.todo.cli;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.service.AccountService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.ListSummary;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TaskService;
import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public final class TodoCli {
    private static final String GUEST_MENU = "۱ ثبت‌نام · ۲ ورود · ۰ پایان";
    private static final String USER_MENU = """
            ۳ خروج از حساب · ۴ ایجاد فهرست · ۵ فهرست‌ها · ۶ حذف فهرست
            ۷ افزودن کار · ۸ کارهای فهرست · ۹ ویرایش کار · ۱۰ تغییر وضعیت
            ۱۱ حذف کار · ۱۲ عقب‌افتاده‌ها · ۰ پایان""";

    private final AccountService accounts;
    private final ListService lists;
    private final TaskService tasks;
    private final BufferedReader input;
    private final PrintWriter output;

    public TodoCli(AccountService accounts, ListService lists, TaskService tasks,
                   Reader input, Writer output) {
        this.accounts = accounts;
        this.lists = lists;
        this.tasks = tasks;
        this.input = new BufferedReader(input);
        this.output = new PrintWriter(output, true);
    }

    public void run() throws IOException {
        output.println("مدیریت کارهای روزانه");
        while (true) {
            output.println(accounts.isSignedIn() ? USER_MENU : GUEST_MENU);
            try {
                String choice = read("شماره عملیات:").strip();
                if (choice.equals("0")) {
                    return;
                }
                execute(choice);
            } catch (EOFException end) {
                return;
            } catch (DomainException error) {
                output.println(error.getMessage());
            } catch (DataAccessException error) {
                output.println("خطا در دسترسی به داده‌ها.");
            }
        }
    }

    private void execute(String choice) throws IOException {
        boolean known = switch (choice) {
            case "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" -> true;
            default -> false;
        };
        if (!known) {
            throw new DomainException("گزینه نامعتبر است.");
        }
        boolean guestOperation = choice.equals("1") || choice.equals("2");
        if (!guestOperation && !accounts.isSignedIn()) {
            throw new DomainException("ابتدا وارد حساب شوید.");
        }
        if (guestOperation && accounts.isSignedIn()) {
            throw new DomainException("ابتدا از حساب فعلی خارج شوید.");
        }
        switch (choice) {
            case "1" -> {
                accounts.register(read("نام کاربری:"), read("رمز عبور:"));
                output.println("ثبت‌نام انجام شد.");
            }
            case "2" -> {
                accounts.login(read("نام کاربری:"), read("رمز عبور:"));
                output.println("ورود انجام شد.");
            }
            case "3" -> {
                accounts.logout();
                output.println("از حساب خارج شدید.");
            }
            case "4" -> {
                TaskList list = lists.createList(read("نام فهرست:"));
                output.println("فهرست ایجاد شد. شناسه: " + list.id());
            }
            case "5" -> printLists();
            case "6" -> {
                lists.deleteList(readId("شناسه فهرست:"));
                output.println("فهرست حذف شد.");
            }
            case "7" -> addTask();
            case "8" -> printTasks(tasks.tasks(readId("شناسه فهرست:")));
            case "9" -> editTask();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> printOverdue();
            default -> throw new IllegalStateException("Unexpected menu option");
        }
    }

    private void printLists() {
        List<ListSummary> summaries = lists.lists();
        if (summaries.isEmpty()) {
            output.println("فهرستی ندارید.");
        }
        for (ListSummary list : summaries) {
            output.printf(Locale.ROOT, "%d | %s | انجام‌نشده: %d%n",
                    list.id(), list.name(), list.remaining());
        }
    }

    private void addTask() throws IOException {
        long listId = readId("شناسه فهرست:");
        lists.list(listId);
        String title = read("عنوان:");
        Priority priority = readPriority();
        LocalDate dueDate = parseDate(read("مهلت میلادی YYYY-MM-DD یا خالی:").strip());
        Task task = tasks.addTask(listId, title, priority, dueDate);
        output.println("کار اضافه شد. شناسه: " + task.id());
    }

    private void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            output.println("این فهرست کاری ندارد.");
        }
        for (Task task : tasks) {
            output.println(formatTask(task));
        }
    }

    private void editTask() throws IOException {
        long taskId = readId("شناسه کار:");
        Task original = tasks.editableTask(taskId);
        String title = read("عنوان جدید یا Enter برای حفظ عنوان:");
        Priority priority = readPriority("اولویت جدید [1 کم، 2 متوسط، 3 زیاد] یا Enter برای حفظ:");
        String dateText = read("مهلت جدید YYYY-MM-DD، خط تیره برای حذف، Enter برای حفظ:").strip();
        LocalDate dueDate = dateText.equals("-") ? null : parseDate(dateText);
        tasks.editTask(taskId, title.isEmpty() ? original.title().value() : title,
                priority == null ? original.priority() : priority, dueDate, !dateText.isEmpty());
        output.println("کار ویرایش شد.");
    }

    private void changeStatus() throws IOException {
        long taskId = readId("شناسه کار:");
        tasks.task(taskId);
        boolean completed = switch (read("وضعیت جدید [1 انجام‌شده، 2 انجام‌نشده]:").strip()) {
            case "1" -> true;
            case "2" -> false;
            default -> throw new DomainException("وضعیت نامعتبر است.");
        };
        tasks.changeStatus(taskId, completed);
        output.println("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() throws IOException {
        long taskId = readId("شناسه کار:");
        tasks.task(taskId);
        String answer = read("تأیید حذف [y/N]:").strip();
        if (!answer.equalsIgnoreCase("y")) {
            output.println("حذف لغو شد.");
            return;
        }
        tasks.deleteTask(taskId);
        output.println("کار حذف شد.");
    }

    private void printOverdue() {
        List<OverdueTask> rows = tasks.overdueTasks();
        if (rows.isEmpty()) {
            output.println("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask row : rows) {
            output.println(formatTask(row.task()) + " | فهرست: " + row.listName());
        }
    }

    private String formatTask(Task task) {
        String priority = switch (task.priority()) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
        String date = task.dueDate() == null ? "بدون مهلت" : task.dueDate().toString();
        String status = task.completed() ? "انجام‌شده" : "انجام‌نشده";
        return String.format(Locale.ROOT, "%d | %s | %s | %s | %s",
                task.id(), task.title().value(), priority, date, status);
    }

    private Priority readPriority() throws IOException {
        Priority value = readPriority("اولویت [1 کم، 2 متوسط، 3 زیاد]:");
        if (value == null) {
            throw new DomainException("اولویت نامعتبر است.");
        }
        return value;
    }

    private Priority readPriority(String prompt) throws IOException {
        return switch (read(prompt).strip()) {
            case "" -> null;
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new DomainException("اولویت نامعتبر است.");
        };
    }

    private LocalDate parseDate(String input) {
        if (input.isEmpty()) {
            return null;
        }
        try {
            if (!input.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                throw new DateTimeParseException("Expected YYYY-MM-DD", input, 0);
            }
            return LocalDate.parse(input);
        } catch (DateTimeParseException failure) {
            throw new DomainException("مهلت باید تاریخ میلادی معتبر به قالب YYYY-MM-DD باشد.");
        }
    }

    private long readId(String prompt) throws IOException {
        try {
            return Long.parseLong(read(prompt).strip());
        } catch (NumberFormatException failure) {
            throw new DomainException("مورد یافت نشد");
        }
    }

    private String read(String prompt) throws IOException {
        output.println(prompt);
        String line = input.readLine();
        if (line == null) {
            throw new EOFException();
        }
        return line;
    }
}
