package ir.aut.todo.model;

public record ListName(String value) {
    public ListName {
        value = Names.normalize(value, 40, "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
    }
}
