package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;

final class OwnedLists {
    private OwnedLists() { }

    static TaskList find(TaskListRepository lists, long id, long owner) {
        return lists.findById(id).filter(list -> list.ownerId() == owner)
                .orElseThrow(OwnedLists::notFound);
    }

    static DomainException notFound() {
        return new DomainException("مورد یافت نشد");
    }
}
