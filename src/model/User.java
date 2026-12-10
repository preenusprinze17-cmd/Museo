package model;

import java.util.regex.Pattern;
import interfaces.UserOperations;
import exception.InvalidInputException;

/**
 * User.java
 * Phase 1 - Core Application Setup and Design
 * Museum Ticket Booking System
 *
 * Represents a registered user (visitor) of the system.
 * Includes constructors, getters/setters, validation,
 * authentication, and custom exception handling.
 */
public class User implements UserOperations {

    // ---------- Attributes ----------
    private int userId;
    private String name;
    private String email;
    private String password;
    private String phone;

    // Simple counter to auto-generate userId
    private static int userCount = 000;

    // ---------- Constructors ----------

    // Default constructor
    public User() {
        this.userId = ++userCount;
    }

    // Parameterized constructor
    public User(String name, String email, String password, String phone)
            throws InvalidInputException {

        this.userId = ++userCount;

        // Collect ALL validation errors
        StringBuilder errors = new StringBuilder();

        // Name validation
        if (name == null || name.trim().isEmpty()) {
            errors.append("• Name cannot be empty.\n");
        } else if (!name.trim().matches("[a-zA-Z ]+")) {
            errors.append("• Name must contain only letters.\n");
        }

        // Email validation
        if (!isValidEmail(email)) {
            errors.append("• Invalid email format.\n");
        }

        // Password validation
        if (!isValidPassword(password)) {
            errors.append("• Password must be at least 6 characters long.\n");
        }

        // Phone validation
        if (!isValidPhone(phone)) {
            errors.append("• Phone number must be 10 digits.\n");
        }

        // If there are errors, throw them together
        if (errors.length() > 0) {
            throw new InvalidInputException(
                    "Validation Errors:\n" + errors.toString()
            );
        }

        // If everything is valid, assign values
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
        this.password = password;
        this.phone = phone.trim();
    }

    // ---------- Getters and Setters ----------

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Name cannot be empty."
            );
        }

        if (!name.trim().matches("[a-zA-Z ]+")) {
            throw new IllegalArgumentException(
                    "Name must contain only letters."
            );
        }

        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(
                    "Invalid email format: " + email
            );
        }

        this.email = email.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {

        if (!isValidPassword(password)) {
            throw new IllegalArgumentException(
                    "Password must be at least 6 characters long."
            );
        }

        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {

        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException(
                    "Phone number must be 10 digits."
            );
        }

        this.phone = phone.trim();
    }

    // ---------- Validation Helper Methods ----------

    private boolean isValidEmail(String email) {

        if (email == null) {
            return false;
        }

        String emailRegex =
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        return Pattern.matches(emailRegex, email.trim());
    }

    private boolean isValidPassword(String password) {

        return password != null &&
               password.length() >= 6;
    }

    private boolean isValidPhone(String phone) {

        if (phone == null) {
            return false;
        }

        String phoneRegex = "^[0-9]{10}$";

        return Pattern.matches(phoneRegex, phone.trim());
    }

    // ---------- Interface Methods ----------

    @Override
    public boolean validateUsername(String username) {

        return username != null &&
               !username.trim().isEmpty();
    }

    @Override
    public boolean validateEmail(String email) {

        return isValidEmail(email);
    }

    // ---------- Authentication ----------

    @Override
    public boolean authenticate(
            String inputEmail,
            String inputPassword) {

        return this.email.equalsIgnoreCase(inputEmail)
                && this.password.equals(inputPassword);
    }

    // ---------- Custom Exception Handling ----------

    public void validateUserInput(
            String name,
            String email) throws InvalidInputException {

        StringBuilder errors = new StringBuilder();

        if (name == null || name.trim().isEmpty()) {
            errors.append("• Name cannot be empty.\n");
        } else if (!name.trim().matches("[a-zA-Z ]+")) {
            errors.append("• Name must contain only letters.\n");
        }

        if (!isValidEmail(email)) {
            errors.append("• Invalid email format.\n");
        }

        if (errors.length() > 0) {
            throw new InvalidInputException(
                    "Validation Errors:\n" + errors.toString()
            );
        }
    }

    // ---------- Display User Details ----------

    public void displayUserInfo() {

        System.out.println("User ID   : " + userId);
        System.out.println("Name      : " + name);
        System.out.println("Email     : " + email);
        System.out.println("Phone     : " + phone);
    }

    // ---------- toString ----------

    @Override
    public String toString() {

        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }

    // ---------- Main Method for Testing ----------

    public static void main(String[] args) {

        try {

            // Test with multiple invalid inputs
            User user1 = new User(
                    "name",
                    "name@gmail.com",
                    "1233",
                    "22"
            );

            user1.displayUserInfo();

            // Authentication test
            System.out.println(
                    "\nLogin test (correct password): " +
                    user1.authenticate(
                            "name@gmail.com",
                            "1233"
                    )
            );

            System.out.println(
                    "Login test (wrong password): " +
                    user1.authenticate(
                            "name@gmail.com",
                            "wrongpass"
                    )
            );

        } catch (InvalidInputException e) {

            System.out.println(e.getMessage());

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Validation Error: " +
                    e.getMessage()
            );
        }
    }
}