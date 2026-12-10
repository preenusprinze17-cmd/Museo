package dao;

import exception.InvalidInputException;
import model.User;

import java.sql.*;

import util.PasswordUtil;

/**
 * UserDAO.java
 * DAO = Data Access Object. Talks to the "users" table.
 * Passwords are saved as a hash (PBKDF2), never as plain text.
 */
public class UserDAO {

    // Is this email already registered?
    public boolean emailExists(String email) throws SQLException {
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Saves a new user. Returns false if the email is already registered.
    public boolean addUser(User user) throws SQLException {
        if (emailExists(user.getEmail())) {
            return false;
        }
        String sql = "INSERT INTO users (name, email, password, phone) VALUES (?, ?, ?, ?)";
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordUtil.hash(user.getPassword()));   // hash, not plain text
            ps.setString(4, user.getPhone());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;   // same email saved at the same moment
        }
    }

    // Used by the console menu: returns the User if the login is correct, otherwise null.
    public User login(String email, String password) throws SQLException, InvalidInputException {
        String sql = "SELECT name, email, password, phone FROM users WHERE email = ?";
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password"))) {
                    return new User(rs.getString("name"), rs.getString("email"),
                                    rs.getString("password"), rs.getString("phone"));
                }
            }
        }
        return null;
    }
}
