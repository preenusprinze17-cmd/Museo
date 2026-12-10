package dao;

import dto.Account;

import java.sql.*;

import util.PasswordUtil;

/** Login for the website. Checks the admins table first, then the users table. */
public class AuthDAO {

    public Account login(String email, String password) throws SQLException {
        if (email == null || password == null) {
            return null;
        }
        String e = email.trim().toLowerCase();
        try (Connection con = Db.get()) {
            Account admin = check(con,
                    "SELECT admin_id, username, password FROM admins WHERE email = ?", e, password, "ADMIN");
            if (admin != null) {
                return admin;
            }
            return check(con,
                    "SELECT user_id, name, password FROM users WHERE email = ?", e, password, "USER");
        }
    }

    private Account check(Connection con, String sql, String email, String password, String role)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString(3))) {
                    return new Account(rs.getInt(1), rs.getString(2), role);
                }
            }
        }
        return null;
    }

    public boolean adminExists(String email) throws SQLException {
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM admins WHERE email = ?")) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void createAdmin(String username, String email, String password) throws SQLException {
        String sql = "INSERT INTO admins (username, email, password) VALUES (?, ?, ?)";
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, PasswordUtil.hash(password));
            ps.executeUpdate();
        }
    }
}
