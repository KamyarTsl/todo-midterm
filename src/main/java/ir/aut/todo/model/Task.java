package ir.aut.todo.model;

import java.time.LocalDate;
import java.util.Objects;

public record Task(long id, long listId, TaskTitle title, Priority priority,
                   LocalDate dueDate, boolean completed) {
    public Task {
        Objects.requireNonNull(title);
        Objects.requireNonNull(priority);
    }

    public Task revise(TaskTitle newTitle, Priority newPriority, LocalDate newDueDate,
                       boolean changeDueDate, LocalDate today) {
        requireOpen();
        if (changeDueDate) {
            validateDueDate(newDueDate, today);
        }
        return new Task(id, listId, newTitle, newPriority, changeDueDate ? newDueDate : dueDate, false);
    }

    public void requireOpen() {
        if (completed) {
            throw new DomainException("کار انجام‌شده قابل ویرایش نیست.");
        }
    }

    public Task withStatus(boolean newStatus) {
        if (completed == newStatus) {
            throw new DomainException("کار از قبل همین وضعیت را دارد.");
        }
        return new Task(id, listId, title, priority, dueDate, newStatus);
    }

    public boolean isOverdue(LocalDate today) {
        return !completed && dueDate != null && dueDate.isBefore(today);
    }

    public static void validateDueDate(LocalDate date, LocalDate today) {
        if (date != null && date.isBefore(today)) {
            throw new DomainException("مهلت نمی‌تواند قبل از امروز باشد.");
        }
    }
}
