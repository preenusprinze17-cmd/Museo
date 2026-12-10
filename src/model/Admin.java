package model;

public class Admin {

    private int adminId;
    private String username;
    private String password;
    private String email;

    // Constructor
    public Admin(int adminId, String username, String password, String email) {
        this.adminId = adminId;
        this.username = username;
        this.password = password;
        this.email = email;
    }

    // Getter methods
    public int getAdminId() {
        return adminId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    // Setter methods
    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Display admin details
    public void displayAdmin() {
        System.out.println("Admin ID: " + adminId);
        System.out.println("Username: " + username);
        System.out.println("Email: " + email);
    }
}