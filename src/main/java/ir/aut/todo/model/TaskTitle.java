package ir.aut.todo.model;

public record TaskTitle(String value) {
    public TaskTitle {
        value = Names.normalize(value, 80, "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
    }
}
