package dto;

/** Who is logged in: id, name and role (USER or ADMIN). */
public class Account {
    public final int id;
    public final String name;
    public final String role;

    public Account(int id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }
}
