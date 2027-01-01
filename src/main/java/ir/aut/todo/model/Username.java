package ir.aut.todo.model;

public record Username(String value) {
    public Username {
        value = Names.normalize(value, Integer.MAX_VALUE, "نام کاربری الزامی است.");
    }
}
